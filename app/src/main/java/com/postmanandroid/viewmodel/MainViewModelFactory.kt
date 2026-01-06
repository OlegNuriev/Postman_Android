package com.postmanandroid.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.postmanandroid.di.AppModule

class MainViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(
            wifiScanner = AppModule.provideWifiScanner(context),
            wifiConnector = AppModule.provideWifiConnector(context),
            knownNetworksRepository = AppModule.provideKnownNetworksRepository(context),
        ) as T
    }
}


