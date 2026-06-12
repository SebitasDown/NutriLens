package com.nutrilens.project.ui.screens.main

import android.Manifest
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.PermissionChecker
import java.io.ByteArrayOutputStream
import java.util.concurrent.atomic.AtomicBoolean
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val SAMPLE_RATE = 16000
private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT

private fun createWavHeader(totalDataLen: Int, sampleRate: Int, bitsPerSample: Int, channels: Int): ByteArray {
    val header = ByteBuffer.allocate(44)
    header.order(ByteOrder.LITTLE_ENDIAN)
    header.put("RIFF".toByteArray())
    header.putInt(36 + totalDataLen)
    header.put("WAVE".toByteArray())
    header.put("fmt ".toByteArray())
    header.putInt(16)
    header.putShort(1)
    header.putShort(channels.toShort())
    header.putInt(sampleRate)
    header.putInt(sampleRate * channels * bitsPerSample / 8)
    header.putShort((channels * bitsPerSample / 8).toShort())
    header.putShort(bitsPerSample.toShort())
    header.put("data".toByteArray())
    header.putInt(totalDataLen)
    return header.array()
}

@Composable
actual fun rememberAudioRecorder(
    onAudioRecorded: (ByteArray) -> Unit,
    onError: (String) -> Unit
): AudioRecorderController {
    val context = LocalContext.current

    var hasAudioPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
            PermissionChecker.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PermissionChecker.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasAudioPermission = isGranted
        if (!isGranted) {
            onError("Permiso de micrófono denegado")
        }
    }

    val audioRecord = remember { mutableStateOf<AudioRecord?>(null) }
    val recordingThread = remember { mutableStateOf<Thread?>(null) }
    val isRecordingFlag = remember { AtomicBoolean(false) }
    val pcmData = remember { ByteArrayOutputStream() }

    val start: () -> Unit = {
        if (!hasAudioPermission) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            try {
                pcmData.reset()
                val bufferSize = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)
                if (bufferSize <= 0) {
                    onError("Tamaño de buffer inválido: $bufferSize")
                } else {
                    val builder = AudioRecord.Builder()
                        .setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION)
                        .setAudioFormat(AudioFormat.Builder()
                            .setEncoding(AUDIO_FORMAT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(CHANNEL_CONFIG)
                            .build())
                        .setBufferSizeInBytes(bufferSize * 2)
                    if (Build.VERSION.SDK_INT >= 31) {
                        builder.setPrivacySensitive(true)
                    }
                    val record = builder.build()
                    audioRecord.value = record
                    if (record.state != AudioRecord.STATE_INITIALIZED) {
                        record.release()
                        audioRecord.value = null
                        onError("No se pudo inicializar el grabador de audio")
                    } else {
                        record.startRecording()
                        if (record.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
                            record.stop()
                            record.release()
                            audioRecord.value = null
                            onError("No se pudo iniciar la grabación")
                        } else {
                            isRecordingFlag.set(true)
                            val watchdog = Thread {
                                try {
                                    Thread.sleep(1500)
                                    if (isRecordingFlag.get()) {
                                        println("[DEBUG] AudioRecorder: WATCHDOG - sin datos por 1.5s, forzando stop")
                                        isRecordingFlag.set(false)
                                        synchronized(pcmData) {
                                            pcmData.reset()
                                        }
                                    }
                                } catch (_: InterruptedException) {
                                    println("[DEBUG] AudioRecorder: WATCHDOG - cancelado (datos recibidos)")
                                }
                            }
                            watchdog.start()
                            val thread = Thread {
                                println("[DEBUG] AudioRecorder: Hilo iniciado, bufferSize=$bufferSize")
                                try {
                                    val shortBuffer = ShortArray(bufferSize / 2)
                                    val byteBuffer = ByteBuffer.allocate(bufferSize)
                                    byteBuffer.order(ByteOrder.LITTLE_ENDIAN)
                                    var iteraciones = 0
                                    var totalBytes = 0
                                    while (isRecordingFlag.get()) {
                                        iteraciones++
                                        val currentRecord = audioRecord.value
                                        val samplesRead = currentRecord?.read(shortBuffer, 0, shortBuffer.size) ?: -1
                                        if (samplesRead > 0) {
                                            watchdog.interrupt()
                                            byteBuffer.clear()
                                            for (i in 0 until samplesRead) {
                                                byteBuffer.putShort(shortBuffer[i])
                                            }
                                            val data = byteBuffer.array().copyOf(samplesRead * 2)
                                            synchronized(pcmData) {
                                                pcmData.write(data)
                                            }
                                            totalBytes += samplesRead * 2
                                            if (iteraciones == 1) {
                                                println("[DEBUG] AudioRecorder: Primeros shorts OK! ($samplesRead samples = ${samplesRead * 2} bytes)")
                                            }
                                        } else if (samplesRead < 0) {
                                            println("[DEBUG] AudioRecorder: read error=$samplesRead (iter=$iteraciones)")
                                            break
                                        }
                                    }
                                    println("[DEBUG] AudioRecorder: Fin bucle. iter=$iteraciones, totalBytes=$totalBytes")
                                } catch (e: Exception) {
                                    println("[DEBUG] AudioRecorder: EXCEPCION en hilo: ${e.message}")
                                }
                            }
                            recordingThread.value = thread
                            thread.start()
                        }
                    }
                }
            } catch (e: Exception) {
                audioRecord.value?.release()
                audioRecord.value = null
                isRecordingFlag.set(false)
                recordingThread.value = null
                onError(e.message ?: "Error al iniciar grabación")
            }
        }
    }

    val stop: () -> ByteArray = {
        try {
            isRecordingFlag.set(false)
            audioRecord.value?.stop()
            audioRecord.value?.release()
            audioRecord.value = null
            recordingThread.value?.join(1000)
            recordingThread.value = null
            val rawPcm: ByteArray
            synchronized(pcmData) {
                rawPcm = pcmData.toByteArray()
            }
            pcmData.reset()
            println("[DEBUG] AudioRecorder: PCM capturado=${rawPcm.size} bytes")
            if (rawPcm.isEmpty()) {
                ByteArray(0)
            } else {
                val wavHeader = createWavHeader(rawPcm.size, SAMPLE_RATE, 16, 1)
                val wavBytes = wavHeader + rawPcm
                println("[DEBUG] AudioRecorder: WAV generado=${wavBytes.size} bytes")
                wavBytes
            }
        } catch (e: Exception) {
            audioRecord.value?.release()
            audioRecord.value = null
            recordingThread.value = null
            onError(e.message ?: "Error al detener grabación")
            ByteArray(0)
        }
    }

    val isRecording: () -> Boolean = {
        audioRecord.value?.recordingState == AudioRecord.RECORDSTATE_RECORDING
    }

    return AudioRecorderController(start, stop, isRecording)
}
