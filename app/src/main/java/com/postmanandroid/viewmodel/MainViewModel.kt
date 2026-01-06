package com.postmanandroid.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.postmanandroid.data.android.network.RealUpdateExecutor
import com.postmanandroid.data.wifi.ConnectionResult
import com.postmanandroid.data.wifi.WifiConnector
import com.postmanandroid.data.wifi.WifiScanner
import com.postmanandroid.domain.RetryPolicy
import com.postmanandroid.domain.model.KnownNetwork
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import android.net.Network
import android.util.Log
import com.postmanandroid.domain.repository.KnownNetworksRepository
import kotlinx.coroutines.Job

class MainViewModel(
    private val wifiScanner: WifiScanner,
    private val wifiConnector: WifiConnector,
    private val knownNetworksRepository: KnownNetworksRepository
) : ViewModel() {

    private val retryPolicy = RetryPolicy()
    private val mutex = Mutex()

    private var currentNetwork: Network? = null

    private val _state = MutableStateFlow<AppState>(AppState.Idle)
    val state: StateFlow<AppState> = _state

    init {
        viewModelScope.launch {
            state.collect { state ->
                when (state) {
                    AppState.Scanning -> {
                        Log.d("VM", "Entered Scanning → auto scan()")
                        scan()
                    }
                    else -> Unit
                }
            }
        }
    }

    /* ===================== PUBLIC API ===================== */

    fun dispatch(event: AppEvent) {
        viewModelScope.launch {
            mutex.withLock {
                _state.value = reduce(_state.value, event)
            }
            handleSideEffects(event)
        }
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            wifiConnector.disconnect()
        }
    }

    /* ===================== SIDE EFFECTS ===================== */

    private fun handleSideEffects(event: AppEvent) {
        when (event) {
            is AppEvent.ConnectClicked -> connect(event.network)
            else -> Unit
        }
    }

    private fun scan() = viewModelScope.launch {

        Log.d("SCAN", "Start scan")

        val visibleSsids: List<String> =
            wifiScanner.scan()

        Log.d("SCAN", "Visible SSIDs = $visibleSsids")

        val knownNetworks: List<KnownNetwork> =
            knownNetworksRepository.getAll()

        val availableNetworks =
            knownNetworks.filter { it.ssid in visibleSsids }

        Log.d("SCAN", "Available networks = $availableNetworks")
        Log.d("SCAN", "Known networks = ${knownNetworks.map { it.ssid }}")
        Log.d("SCAN", "Visible SSIDs = $visibleSsids")
        Log.d("SCAN", "Known networks = ${knownNetworks.map { it.ssid }}")


        dispatch(
            AppEvent.NetworksScanned(availableNetworks)
        )
    }


    private fun connect(network: KnownNetwork) = viewModelScope.launch {
        Log.d("VM", "Connect clicked: ${network.ssid}")
        val result = wifiConnector.connect(
            network = network,
            onLost = {
                dispatch(
                    AppEvent.UpdateFailed(ErrorReason.WIFI_DISCONNECTED)
                )
            }
        )
        Log.d("VM", "Connect result = $result")
        when (result) {
            ConnectionResult.Success -> {
                currentNetwork = wifiConnector.getCurrentNetwork() as? Network

                dispatch(AppEvent.WifiConnected)
                update(network, startAttempt = 1)
            }

            ConnectionResult.Failure -> {
                dispatch(
                    AppEvent.UpdateFailed(
                        ErrorReason.WIFI_CONNECTION_FAILED
                    )
                )
            }
        }
    }
    private companion object {
        const val TAG = "PostmanAndroid"
    }


    private fun update(
        network: KnownNetwork,
        startAttempt: Int
    ): Job = viewModelScope.launch {

        Log.d("VM", "Start update for ${network.ssid}")

        var attempt = startAttempt

        while (true) {

            dispatch(AppEvent.UpdateStarted(attempt))

            val net = currentNetwork
            if (net == null) {
                dispatch(AppEvent.UpdateFailed(ErrorReason.WIFI_DISCONNECTED))
                return@launch
            }

            val updater = RealUpdateExecutor(net)

            val success = try {
                updater.execute(network)
            } catch (e: Exception) {
                false
            }

            if (success) {
                wifiConnector.disconnect()
                currentNetwork = null
                dispatch(AppEvent.UpdateSucceeded)
                return@launch
            }

            val reason = ErrorReason.SERVER_ERROR

            if (!reason.isRetryable() || attempt >= retryPolicy.maxAttempts) {
                wifiConnector.disconnect()
                currentNetwork = null
                dispatch(AppEvent.UpdateFailed(reason))
                return@launch
            }

            delay(retryPolicy.delayMillis)
            attempt++
        }
    }


    /* ===================== REDUCER ===================== */

    private fun reduce(
        state: AppState,
        event: AppEvent
    ): AppState =
        when (state) {

            AppState.Idle -> when (event) {
                AppEvent.StartScan -> AppState.Scanning
                else -> state
            }

            AppState.Scanning -> when (event) {
                is AppEvent.NetworksScanned ->
                    AppState.Ready(
                        networks = event.networks
                    )
                else -> state
            }

            is AppState.Ready -> when (event) {
                is AppEvent.ConnectClicked ->
                    AppState.Connecting(event.network)
                else -> state
            }

            is AppState.Connecting -> when (event) {
                AppEvent.WifiConnected ->
                    AppState.Connected(state.network)

                is AppEvent.UpdateFailed ->
                    AppState.Error(state.network, event.reason)

                else -> state
            }

            is AppState.Connected -> when (event) {
                is AppEvent.UpdateStarted ->
                    AppState.Updating(state.network, event.attempt)
                else -> state
            }

            is AppState.Updating -> when (event) {
                AppEvent.UpdateSucceeded ->
                    AppState.Success(state.network)

                is AppEvent.UpdateFailed ->
                    AppState.Error(state.network, event.reason)

                else -> state
            }

            is AppState.Success -> when (event) {
                AppEvent.UpdateFinished ->
                    AppState.Scanning
                else -> state
            }

            is AppState.Error -> when (event) {
                AppEvent.Reset -> AppState.Scanning
                else -> state
            }
        }

}
