package com.driveui.carlauncher.system

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import androidx.core.content.ContextCompat
import com.driveui.carlauncher.model.BluetoothStatus
import com.driveui.carlauncher.model.SystemStatusSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SystemStatusRepository(context: Context) {

    private val appContext = context.applicationContext
    private val connectivityManager =
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val bluetoothManager =
        appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager

    private val _status = MutableStateFlow(SystemStatusSnapshot())
    val status: StateFlow<SystemStatusSnapshot> = _status.asStateFlow()

    private var use24Hour: Boolean = false
    private var started = false

    private val timeAndBtReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshAll()
        }
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            refreshAll()
        }

        override fun onLost(network: Network) {
            refreshAll()
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            refreshAll()
        }
    }

    fun start() {
        if (!started) {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_TIME_TICK)
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
                addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
                addAction(BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED)
            }
            ContextCompat.registerReceiver(
                appContext,
                timeAndBtReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
            try {
                connectivityManager?.registerDefaultNetworkCallback(networkCallback)
            } catch (_: Exception) {
            }
            started = true
        }
        refreshAll()
    }

    fun stop() {
        if (started) {
            try {
                appContext.unregisterReceiver(timeAndBtReceiver)
            } catch (_: IllegalArgumentException) {
            }
            try {
                connectivityManager?.unregisterNetworkCallback(networkCallback)
            } catch (_: Exception) {
            }
            started = false
        }
    }

    fun setUse24HourClock(use24h: Boolean) {
        if (use24Hour != use24h) {
            use24Hour = use24h
            refreshAll()
        }
    }

    fun refreshAll() {
        val now = Date()
        val locale = Locale.getDefault()
        val timePattern = if (use24Hour) "HH:mm" else "h:mm"
        val formattedTime = SimpleDateFormat(timePattern, locale).format(now)
        val amPm = if (use24Hour) "" else SimpleDateFormat("a", locale).format(now)
        val formattedDate = SimpleDateFormat("EEE, MMM d", locale).format(now)

        _status.value = SystemStatusSnapshot(
            formattedTime = formattedTime,
            amPmLabel = amPm,
            formattedDate = formattedDate,
            isWifiConnected = checkWifiConnected(),
            bluetoothStatus = checkBluetoothStatus()
        )
    }

    private fun checkWifiConnected(): Boolean {
        val cm = connectivityManager ?: return false
        return try {
            val activeNetwork = cm.activeNetwork ?: return false
            val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        } catch (_: Exception) {
            false
        }
    }

    private fun checkBluetoothStatus(): BluetoothStatus {
        val adapter = bluetoothManager?.adapter ?: return BluetoothStatus.UNKNOWN
        return try {
            if (!adapter.isEnabled) {
                return BluetoothStatus.OFF
            }
            val canReadConnection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                ContextCompat.checkSelfPermission(
                    appContext,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
            if (!canReadConnection) {
                return BluetoothStatus.ON
            }
            val a2dpState = adapter.getProfileConnectionState(BluetoothProfile.A2DP)
            val headsetState = adapter.getProfileConnectionState(BluetoothProfile.HEADSET)
            if (a2dpState == BluetoothProfile.STATE_CONNECTED ||
                headsetState == BluetoothProfile.STATE_CONNECTED
            ) {
                BluetoothStatus.CONNECTED
            } else {
                BluetoothStatus.ON
            }
        } catch (_: SecurityException) {
            BluetoothStatus.UNKNOWN
        } catch (_: Exception) {
            BluetoothStatus.UNKNOWN
        }
    }
}
