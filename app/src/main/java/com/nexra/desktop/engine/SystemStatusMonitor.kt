package com.nexra.desktop.engine

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.BatteryManager
import com.nexra.desktop.data.model.NetworkType
import com.nexra.desktop.data.model.SystemStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SystemStatusMonitor(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val _status = MutableStateFlow(SystemStatus())
    val status: StateFlow<SystemStatus> = _status.asStateFlow()

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private var clockJob: Job? = null
    private var isStarted = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent == null) return
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val statusInt = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val isCharging = statusInt == BatteryManager.BATTERY_STATUS_CHARGING ||
                statusInt == BatteryManager.BATTERY_STATUS_FULL

            if (level >= 0 && scale > 0) {
                val pct = ((level * 100f) / scale).toInt().coerceIn(0, 100)
                _status.update {
                    it.copy(
                        batteryPercent = pct,
                        isCharging = isCharging,
                        hasBatteryInfo = true
                    )
                }
            }
        }
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            refreshNetwork()
        }

        override fun onLost(network: Network) {
            refreshNetwork()
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            refreshNetwork()
        }
    }

    fun start() {
        if (isStarted) return
        isStarted = true

        runCatching {
            val stickyBattery = context.registerReceiver(
                batteryReceiver,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            )
            if (stickyBattery != null) {
                batteryReceiver.onReceive(context, stickyBattery)
            }
        }

        runCatching {
            connectivityManager.registerDefaultNetworkCallback(networkCallback)
        }
        refreshNetwork()

        clockJob = scope.launch(Dispatchers.Main) {
            while (isActive) {
                updateClock()
                delay(15_000L)
            }
        }
    }

    fun stop() {
        if (!isStarted) return
        isStarted = false
        clockJob?.cancel()
        clockJob = null
        runCatching { context.unregisterReceiver(batteryReceiver) }
        runCatching { connectivityManager.unregisterNetworkCallback(networkCallback) }
    }

    fun refreshClock() {
        updateClock()
    }

    private fun updateClock() {
        val now = Date()
        val locale = Locale.getDefault()
        val timeFormat = SimpleDateFormat("HH:mm", locale)
        val dateFormat = SimpleDateFormat("EEE, MMM d", locale)
        _status.update {
            it.copy(
                timeText = timeFormat.format(now),
                dateText = dateFormat.format(now)
            )
        }
    }

    private fun refreshNetwork() {
        val activeNetwork = connectivityManager.activeNetwork
        val caps = if (activeNetwork != null) {
            connectivityManager.getNetworkCapabilities(activeNetwork)
        } else null

        val type = when {
            caps == null -> NetworkType.NONE
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkType.WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkType.ETHERNET
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkType.CELLULAR
            else -> NetworkType.NONE
        }
        _status.update { it.copy(networkType = type) }
    }
}
