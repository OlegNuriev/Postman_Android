package com.postmanandroid.data.wifi

import android.net.Network
import com.postmanandroid.domain.model.KnownNetwork

interface WifiConnector {

    suspend fun connect(
        network: KnownNetwork,
        onLost: () -> Unit
    ): ConnectionResult

   // fun getCurrentNetwork(): Any?

    fun disconnect()
    fun getCurrentNetwork(): Network?
}

