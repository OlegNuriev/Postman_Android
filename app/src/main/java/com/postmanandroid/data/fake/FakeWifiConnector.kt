package com.postmanandroid.data.fake

import android.net.Network
import com.postmanandroid.data.wifi.ConnectionResult
import com.postmanandroid.data.wifi.WifiConnector
import com.postmanandroid.domain.model.KnownNetwork
import kotlinx.coroutines.delay

class FakeWifiConnector : WifiConnector {

    private var connected = false

    override suspend fun connect(
        network: KnownNetwork,
        onLost: () -> Unit
    ): ConnectionResult {
        delay(1500)

        connected = network.ssid != "Офис-WiFi"
        return if (connected) {
            ConnectionResult.Success
        } else {
            ConnectionResult.Failure
        }
    }

    override fun disconnect() {
        connected = false
    }

    override fun getCurrentNetwork(): Network? = null
}
