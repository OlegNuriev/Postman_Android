package com.postmanandroid.domain.repository

import com.postmanandroid.domain.model.KnownNetwork

interface KnownNetworksRepository {
    fun getAll(): List<KnownNetwork>
}
