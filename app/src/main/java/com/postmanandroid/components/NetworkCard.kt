package com.postmanandroid.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.postmanandroid.domain.model.KnownNetwork
import com.postmanandroid.domain.model.UiNetworkStatus

@Composable
fun NetworkCard(
    network: KnownNetwork,
    status: UiNetworkStatus,
    enabled: Boolean,
    onConnect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(Modifier.padding(16.dp)) {

            Text(
                text = network.ssid,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(8.dp))

            when (status) {
                UiNetworkStatus.IDLE -> {
                    Button(
                        onClick = onConnect,
                        enabled = enabled
                    ) {
                        Text("Подключиться")
                    }
                }

                UiNetworkStatus.CONNECTING -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text("Подключение...")
                    }
                }

                UiNetworkStatus.SUCCESS -> {
                    Text("✅ Обновление завершено")
                }

                UiNetworkStatus.ERROR -> {
                    Text("❌ Ошибка обновления")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onConnect) {
                        Text("Повторить")
                    }
                }
            }
        }
    }
}
