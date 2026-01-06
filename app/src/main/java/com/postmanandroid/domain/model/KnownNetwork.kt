package com.postmanandroid.domain.model

data class KnownNetwork(
    val id: String,
    val ssid: String,
    val password: String?,
    val baseUrl: String,
    val updateEndpoint: String
)