package com.postmanandroid.data.wifi

interface WifiScanner {
    suspend fun scan(): List<String>
}