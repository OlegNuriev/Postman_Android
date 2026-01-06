package com.postmanandroid.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.postmanandroid.ui.theme.toUserMessage
import com.postmanandroid.viewmodel.AppState

@Composable
fun StateBanner(state: AppState) {
    when (state) {

        AppState.Scanning ->
            Banner("🔍 Сканирование сетей")

        is AppState.Connecting ->
            Banner("📡 Подключение к ${state.network.ssid}")

        is AppState.Updating -> {
            val text =
                if (state.attempt > 1)
                    "Повторная попытка (${state.attempt})"
                else
                    "Обновление данных…"

            Banner(text)
        }

        is AppState.Success ->
            Banner("✅ Обновление завершено")

        is AppState.Error ->
            Banner(state.reason.toUserMessage())


        else -> Unit
    }
}

@Composable
private fun Banner(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(12.dp)
        )
    }
}
