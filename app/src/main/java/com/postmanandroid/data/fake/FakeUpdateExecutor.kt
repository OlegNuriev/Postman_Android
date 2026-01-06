package com.postmanandroid.data.fake

import com.postmanandroid.data.network.UpdateExecutor
import com.postmanandroid.domain.model.KnownNetwork
import kotlinx.coroutines.delay

class FakeUpdateExecutor : UpdateExecutor {

    override suspend fun execute(network: KnownNetwork): Boolean {
        delay(2000)

        return network.ssid == "Склад-WiFi"
    }
}
