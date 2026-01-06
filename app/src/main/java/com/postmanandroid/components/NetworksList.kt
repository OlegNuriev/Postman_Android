package com.postmanandroid.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.postmanandroid.domain.model.KnownNetwork
import com.postmanandroid.domain.model.UiNetworkStatus

@Composable
fun NetworksList(
    networks: List<KnownNetwork>,
    enabled: Boolean,
    status: UiNetworkStatus,
    onConnect: (KnownNetwork) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        items(items = networks) { network ->
            NetworkCard(
                network = network,
                enabled = enabled,
                status = status,
                onConnect = { onConnect(network) }
            )
        }
    }
}

