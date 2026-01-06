package com.postmanandroid.data.android.network

import android.net.Network
import android.util.Log
import com.postmanandroid.data.network.UpdateExecutor
import com.postmanandroid.domain.model.KnownNetwork
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class RealUpdateExecutor(
    private val network: Network
) : UpdateExecutor {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .socketFactory(network.socketFactory)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    override suspend fun execute(
        networkData: KnownNetwork
    ): Boolean = withContext(Dispatchers.IO) {

        val url =
            networkData.baseUrl.trimEnd('/') +
                    networkData.updateEndpoint +  "?networkId=${networkData.id}"

        Log.d("HTTP", "Executing update request")
        Log.d("HTTP", "URL = $url")
        Log.d("HTTP", "Network = $network")

        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        try {

            Log.d("HTTP", "Sending request...")

            client
                .newCall(request)
                .execute()
                .use { response ->

                    Log.d("HTTP", "Response code = ${response.code}")
                    Log.d("HTTP", "Response message = ${response.message}")

                    val body = response.body?.string()
                    Log.d("HTTP", "Response body = $body")

                    response.isSuccessful
                }

        } catch (e: Exception) {

            Log.e(
                "HTTP",
                "Request failed: ${e.javaClass.simpleName}: ${e.message}",
                e
            )
            false
        }
    }


}
