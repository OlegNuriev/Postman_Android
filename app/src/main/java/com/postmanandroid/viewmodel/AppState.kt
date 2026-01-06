package com.postmanandroid.viewmodel

import com.postmanandroid.domain.model.KnownNetwork

sealed interface AppState {

    object Idle : AppState

    object Scanning : AppState

    data class Ready(
        val networks: List<KnownNetwork>
    ) : AppState

    data class Connecting(
        val network: KnownNetwork
    ) : AppState

    data class Connected(
        val network: KnownNetwork
    ) : AppState

    data class Updating(
        val network: KnownNetwork,
        val attempt: Int
    ) : AppState

    /** Экран "Обновление завершено" */
    data class Success(
        val network: KnownNetwork
    ) : AppState

    data class Error(
        val network: KnownNetwork?,
        val reason: ErrorReason
    ) : AppState
}
