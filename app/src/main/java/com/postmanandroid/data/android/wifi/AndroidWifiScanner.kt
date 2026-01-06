package com.postmanandroid.data.android.wifi

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.wifi.ScanResult
import android.net.wifi.WifiManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.postmanandroid.data.wifi.WifiScanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidWifiScanner(
    private val context: Context
) : WifiScanner {

    private val wifiManager: WifiManager =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

    override suspend fun scan(): List<String> = withContext(Dispatchers.IO) {

        if (!wifiManager.isWifiEnabled) {
            Log.e("WIFI", "Wi-Fi disabled")
            return@withContext emptyList()
        }

        if (!isLocationEnabled()) {
            Log.e("LOCATION", "Location disabled → Wi-Fi scan blocked")
            return@withContext emptyList()
        }
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            Log.e("PERMISSION", "Missing ACCESS_FINE_LOCATION")
            return@withContext emptyList()
        }

        Log.d("SCAN", "Starting Wi-Fi scan")

        val started = wifiManager.startScan()
        Log.d("SCAN", "wifiManager.startScan() = $started")

        val results: List<ScanResult> = wifiManager.scanResults

        val ssids = results
            .mapNotNull { it.SSID }
            .filter { it.isNotBlank() }
            .distinct()

        Log.d("SCAN", "Scan results count = ${results.size}")
        Log.d("SCAN", "Visible SSIDs = $ssids")

        ssids
    }

    private fun isLocationEnabled(): Boolean {
        val lm =
            context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return lm.isLocationEnabled
    }
}
