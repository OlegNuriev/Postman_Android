package com.postmanandroid.data.fake

import com.postmanandroid.domain.model.KnownNetwork
import com.postmanandroid.domain.repository.KnownNetworksRepository

class FakeKnownNetworksRepository : KnownNetworksRepository {

    override fun getAll(): List<KnownNetwork> = listOf(
        KnownNetwork(
            id = "test",
            ssid = "Test-WiFi",
            password = "12345678",
            baseUrl = "http://127.0.0.1:3000",
            updateEndpoint = "/api/update"
        )
    )
}
