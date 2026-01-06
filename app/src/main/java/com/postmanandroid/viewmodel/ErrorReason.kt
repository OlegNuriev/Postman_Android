package com.postmanandroid.viewmodel

enum class ErrorReason {
    WIFI_CONNECTION_FAILED,
    WIFI_DISCONNECTED,
    SERVER_TIMEOUT,
    SERVER_ERROR,
    USER_LEFT_APP,
    UNKNOWN;
    fun isRetryable(): Boolean =
        this == SERVER_ERROR || this == SERVER_TIMEOUT
}
