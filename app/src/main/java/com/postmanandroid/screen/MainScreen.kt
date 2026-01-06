package com.postmanandroid.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.postmanandroid.components.NetworksList
import com.postmanandroid.components.StateBanner
import com.postmanandroid.components.LoadingView
import com.postmanandroid.components.ResultView
import com.postmanandroid.domain.model.UiNetworkStatus
import com.postmanandroid.viewmodel.*
import com.postmanandroid.viewmodel.AppState
import androidx.compose.runtime.collectAsState



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.dispatch(AppEvent.StartScan)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Postman Android") }
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // ---------- ОБЩИЕ UI-ФЛАГИ (ПУНКТ 4) ----------
            val isBusy =
                state is AppState.Connecting ||
                        state is AppState.Updating

            val networkStatus = when (state) {
                is AppState.Connecting -> UiNetworkStatus.CONNECTING
                is AppState.Updating -> UiNetworkStatus.CONNECTING
                is AppState.Success -> UiNetworkStatus.SUCCESS
                is AppState.Error -> UiNetworkStatus.ERROR
                else -> UiNetworkStatus.IDLE
            }

            when (val s = state) {

                AppState.Idle,
                AppState.Scanning -> {
                    StateBanner(s)
                    LoadingView("Сканирование сетей...")
                }

                is AppState.Ready -> {
                    Column {
                        StateBanner(s)

                        NetworksList(
                            networks = s.networks,
                            enabled = !isBusy,
                            status = networkStatus,
                            onConnect = { network ->
                                viewModel.dispatch(
                                    AppEvent.ConnectClicked(network)
                                )
                            }
                        )
                    }
                }

                is AppState.Connecting -> {
                    StateBanner(s)
                    LoadingView("Подключение к ${s.network.ssid}...")
                }

                is AppState.Connected -> {
                    StateBanner(s)
                    LoadingView("Подключено к ${s.network.ssid}")
                }

                is AppState.Updating -> {
                    StateBanner(s)
                    LoadingView("Обновление...")
                }

                is AppState.Success -> {
                    StateBanner(s)
                    ResultView(
                        message = "Обновление завершено: ${s.network.ssid}",
                        onOk = { viewModel.dispatch(AppEvent.UpdateFinished) }
                    )
                }

                is AppState.Error -> {
                    StateBanner(s)
                    ResultView(
                        message = "Ошибка: ${s.reason}",
                         onOk = { viewModel.dispatch(AppEvent.Reset) }
                    )
                }
            }

        }
    }
}
