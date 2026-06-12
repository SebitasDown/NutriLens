package com.nutrilens.project.storage

import platform.Foundation.NSUserDefaults

actual object KeyValueStore {
    private const val KEY_PREFIX = "nutrilens_"

    actual fun save(key: String, value: String) {
        NSUserDefaults.standardUserDefaults.setObject(value, forKey = "$KEY_PREFIX$key")
    }

    actual fun get(key: String): String? {
        return NSUserDefaults.standardUserDefaults.stringForKey("$KEY_PREFIX$key")
    }

    actual fun remove(key: String) {
        NSUserDefaults.standardUserDefaults.removeObjectForKey("$KEY_PREFIX$key")
    }

    actual fun clear() {
        val defaults = NSUserDefaults.standardUserDefaults
        val dict = defaults.dictionaryRepresentation()
        for (k in dict.keys) {
            val str = k as? String ?: continue
            if (str.startsWith(KEY_PREFIX)) {
                defaults.removeObjectForKey(str)
            }
        }
    }
}
