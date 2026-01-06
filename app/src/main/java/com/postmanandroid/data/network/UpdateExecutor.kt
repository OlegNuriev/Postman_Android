package com.postmanandroid.data.network

import com.postmanandroid.domain.model.KnownNetwork

interface UpdateExecutor {
    suspend fun execute(network: KnownNetwork): Boolean
}
