package com.postmanandroid.ui.theme

import com.postmanandroid.viewmodel.ErrorReason

fun ErrorReason.toUserMessage(): String =
    when (this) {
        ErrorReason.WIFI_CONNECTION_FAILED ->
            "Не удалось подключиться к Wi-Fi"
        ErrorReason.WIFI_DISCONNECTED ->
            "Соединение с Wi-Fi прервано"
        ErrorReason.SERVER_TIMEOUT ->
            "Сервер не ответил"
        ErrorReason.SERVER_ERROR ->
            "Ошибка сервера"
        ErrorReason.USER_LEFT_APP ->
            "Приложение было свернуто"
        ErrorReason.UNKNOWN ->
            "Неизвестная ошибка"
    }