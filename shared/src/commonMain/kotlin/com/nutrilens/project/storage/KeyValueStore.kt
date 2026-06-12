package com.nutrilens.project.storage

expect object KeyValueStore {
    fun save(key: String, value: String)
    fun get(key: String): String?
    fun remove(key: String)
    fun clear()
}
