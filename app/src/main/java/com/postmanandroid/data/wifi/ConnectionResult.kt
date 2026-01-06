package com.postmanandroid.data.wifi

sealed interface ConnectionResult {
    object Success : ConnectionResult
    object Failure : ConnectionResult
}
