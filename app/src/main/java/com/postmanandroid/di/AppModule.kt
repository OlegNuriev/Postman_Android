package com.postmanandroid.di

import android.content.Context
import com.postmanandroid.data.android.wifi.AndroidWifiConnector
import com.postmanandroid.data.android.wifi.AndroidWifiScanner
import com.postmanandroid.data.config.AssetsKnownNetworksRepository
import com.postmanandroid.data.fake.*
import com.postmanandroid.data.network.UpdateExecutor
import com.postmanandroid.data.wifi.WifiConnector
import com.postmanandroid.data.wifi.WifiScanner
import com.postmanandroid.domain.repository.KnownNetworksRepository


object AppModule {
          fun provideWifiScanner(
            context: Context
        ): WifiScanner =
            if (AppConfig.USE_FAKE) {
                FakeWifiScanner()
            } else {
                AndroidWifiScanner(context)
            }

        fun provideKnownNetworksRepository(
            context: Context
        ): KnownNetworksRepository =
            if (AppConfig.USE_FAKE) {
                FakeKnownNetworksRepository()
            } else {
                AssetsKnownNetworksRepository(context)
            }

        fun provideWifiConnector(
            context: Context
        ): WifiConnector =
            if (AppConfig.USE_FAKE) {
                FakeWifiConnector()
            } else {
                AndroidWifiConnector(context)
            }
}
