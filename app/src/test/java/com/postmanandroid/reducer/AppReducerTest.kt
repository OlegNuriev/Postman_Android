package com.postmanandroid.reducer

import com.postmanandroid.domain.model.KnownNetwork
import com.postmanandroid.viewmodel.*
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class AppReducerTest {

    private lateinit var reducer: AppReducer

    private val testNetwork = KnownNetwork(
        id = "1",
        ssid = "Test-WiFi",
        password = "12345678",
        baseUrl = "http://192.168.1.1",
        updateEndpoint = "/api/update"
    )

    @Before
    fun setUp() {
        reducer = AppReducer()
    }

    // ---------------- IDLE ----------------

    @Test
    fun `Idle + StartScan to Scanning`() {
        val result = reducer.reduce(
            AppState.Idle,
            AppEvent.StartScan
        )

        assertEquals(AppState.Scanning, result)
    }

    // ---------------- SCANNING ----------------

    @Test
    fun `Scanning + NetworksScanned to Ready`() {
        val result = reducer.reduce(
            AppState.Scanning,
            AppEvent.NetworksScanned(listOf(testNetwork))
        )

        assertEquals(
            AppState.Ready(listOf(testNetwork)),
            result
        )
    }


    // ---------------- READY ----------------

    @Test
    fun `Ready + ConnectClicked to Connecting`() {
        val state = AppState.Ready(listOf(testNetwork))

        val result = reducer.reduce(
            state,
            AppEvent.ConnectClicked(testNetwork)
        )

        assertEquals(
            AppState.Connecting(testNetwork),
            result
        )
    }

    // ---------------- CONNECTING ----------------

    @Test
    fun `Connecting + WifiConnected to Connected`() {
        val state = AppState.Connecting(testNetwork)

        val result = reducer.reduce(
            state,
            AppEvent.WifiConnected
        )

        assertEquals(
            AppState.Connected(testNetwork),
            result
        )
    }

    // ---------------- CONNECTED ----------------

    @Test
    fun `Connected + UpdateStarted to Updating attempt 1`() {
        val state = AppState.Connected(testNetwork)

        val result = reducer.reduce(
            state,
            AppEvent.UpdateStarted(attempt = 1)
        )

        assertEquals(
            AppState.Updating(testNetwork, attempt = 1),
            result
        )
    }

    // ---------------- UPDATING ----------------

    @Test
    fun `Updating + UpdateSucceeded to Success`() {
        val state = AppState.Updating(testNetwork, attempt = 1)

        val result = reducer.reduce(
            state,
            AppEvent.UpdateSucceeded
        )

        assertEquals(
            AppState.Success(testNetwork),
            result
        )
    }

    @Test
    fun `Updating + UpdateFailed to Error`() {
        val state = AppState.Updating(testNetwork, attempt = 1)

        val result = reducer.reduce(
            state,
            AppEvent.UpdateFailed(ErrorReason.SERVER_ERROR)
        )

        assertEquals(
            AppState.Error(testNetwork, ErrorReason.SERVER_ERROR),
            result
        )
    }

    // ---------------- RESET ----------------

    @Test
    fun `Error + Reset to Ready`() {
        val state = AppState.Error(
            testNetwork,
            ErrorReason.SERVER_ERROR
        )

        val result = reducer.reduce(
            state,
            AppEvent.Reset
        )

        assertEquals(
            AppState.Ready(emptyList()),
            result
        )
    }
}
