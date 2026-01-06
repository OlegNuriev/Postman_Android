package com.postmanandroid.data.fake

import com.postmanandroid.data.wifi.WifiScanner
import kotlinx.coroutines.delay

class FakeWifiScanner : WifiScanner {

    override suspend fun scan(): List<String> {
        delay(1000)
        return listOf(
            "Склад-WiFi",
            "Офис-WiFi"
        )
    }
}
