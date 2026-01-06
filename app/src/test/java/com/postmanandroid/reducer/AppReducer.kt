package com.postmanandroid.reducer

import com.postmanandroid.viewmodel.*

class AppReducer {

    fun reduce(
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
                    AppState.Ready(event.networks)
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
                AppEvent.Reset -> AppState.Ready(emptyList())
                else -> state
            }

            is AppState.Error -> when (event) {
                AppEvent.Reset -> AppState.Ready(emptyList())
                else -> state
            }
        }
}
