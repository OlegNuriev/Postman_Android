package com.postmanandroid.data.android.wifi

import android.content.Context
import android.net.*
import android.net.wifi.WifiNetworkSpecifier
import androidx.core.content.getSystemService
import com.postmanandroid.data.wifi.ConnectionResult
import com.postmanandroid.data.wifi.WifiConnector
import com.postmanandroid.domain.model.KnownNetwork
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class AndroidWifiConnector(
    context: Context
) : WifiConnector {

    private val connectivityManager =
        context.getSystemService<ConnectivityManager>()
            ?: error("ConnectivityManager not available")

    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var currentNetwork: Network? = null

    fun getBoundNetwork(): Network? = currentNetwork
    override fun getCurrentNetwork(): Network? = currentNetwork

    override suspend fun connect(
        network: KnownNetwork,
        onLost: () -> Unit
    ): ConnectionResult =
        suspendCancellableCoroutine { cont ->

            networkCallback?.let {
                connectivityManager.unregisterNetworkCallback(it)
            }
            networkCallback = null
            currentNetwork = null

            val specifier = WifiNetworkSpecifier.Builder()
                .setSsid(network.ssid)
                .apply {
                    network.password?.let { password ->
                        setWpa2Passphrase(password)
                    }
                }
                .build()

            val request = NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .setNetworkSpecifier(specifier)
                .build()

            val callback = object : ConnectivityManager.NetworkCallback() {

                override fun onAvailable(net: Network) {
                    currentNetwork = net
                    connectivityManager.bindProcessToNetwork(net)

                    if (cont.isActive) {
                        cont.resume(ConnectionResult.Success)
                    }
                }

                override fun onUnavailable() {
                    if (cont.isActive) {
                        cont.resume(ConnectionResult.Failure)
                    }
                }

                override fun onLost(net: Network) {
                    currentNetwork = null
                    connectivityManager.bindProcessToNetwork(null)

                    onLost()
                }
            }

            networkCallback = callback
            connectivityManager.requestNetwork(request, callback)

            cont.invokeOnCancellation {
                 disconnect()
            }
        }

    override fun disconnect() {
        networkCallback?.let {
            connectivityManager.unregisterNetworkCallback(it)
        }

        connectivityManager.bindProcessToNetwork(null)
        networkCallback = null
        currentNetwork = null
    }
}

