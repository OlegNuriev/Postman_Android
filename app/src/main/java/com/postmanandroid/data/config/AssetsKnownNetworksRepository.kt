package com.postmanandroid.data.config

import android.content.Context
import com.postmanandroid.domain.model.KnownNetwork
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.postmanandroid.domain.repository.KnownNetworksRepository

class AssetsKnownNetworksRepository(
    private val context: Context,
    private val gson: Gson = Gson()
) : KnownNetworksRepository {

   override fun getAll(): List<KnownNetwork> {
        val json = context.assets
            .open("networks.json")
            .bufferedReader()
            .use { it.readText() }

       android.util.Log.d("ASSETS", "networks.json content:\n$json")

       val type = object : TypeToken<List<KnownNetwork>>() {}.type
        return gson.fromJson(json, type)
    }
}
