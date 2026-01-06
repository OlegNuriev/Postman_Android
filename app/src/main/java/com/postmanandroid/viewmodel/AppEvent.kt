package com.postmanandroid.viewmodel

import com.postmanandroid.domain.model.KnownNetwork

sealed interface AppEvent {

    /** Запуск сканирования */
    object StartScan : AppEvent

    /** Результат сканирования */
    data class NetworksScanned(
        val networks: List<KnownNetwork>
    ) : AppEvent

    /** Пользователь нажал на сеть */
    data class ConnectClicked(
        val network: KnownNetwork
    ) : AppEvent

    /** Wi-Fi успешно подключён */
    object WifiConnected : AppEvent

    /** Началась попытка обновления */
    data class UpdateStarted(
        val attempt: Int
    ) : AppEvent

    /** Обновление успешно */
    object UpdateSucceeded : AppEvent

    /** Обновление завершено → пользователь нажал ОК */
    object UpdateFinished : AppEvent

    /** Ошибка */
    data class UpdateFailed(
        val reason: ErrorReason
    ) : AppEvent

    /** Сброс состояния (fallback) */
    object Reset : AppEvent
}
