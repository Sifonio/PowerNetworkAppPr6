package com.example.powernetworkapppr6.data

import android.app.ActivityManager
import android.content.Context
import android.net.TrafficStats
import android.os.BatteryManager
import android.os.Process
import android.os.SystemClock

object DeviceResourceUtil {

    private var lastCpuTimeMs: Long = Process.getElapsedCpuTime()
    private var lastWallTimeMs: Long = SystemClock.elapsedRealtime()
    private var lastNetworkBytes: Long = getTotalTrafficBytes()

    fun getMemoryUsagePercent(context: Context): Int {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        if (mi.totalMem <= 0L) return 0
        val used = mi.totalMem - mi.availMem
        return ((used * 100) / mi.totalMem).toInt().coerceIn(0, 100)
    }

    fun getBatteryLevelPercent(context: Context): Int {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        return level.coerceIn(0, 100)
    }

    fun getCpuUsagePercent(): Int {
        val nowCpu = Process.getElapsedCpuTime()
        val nowWall = SystemClock.elapsedRealtime()
        val deltaWall = (nowWall - lastWallTimeMs).coerceAtLeast(1L)
        val deltaCpu = (nowCpu - lastCpuTimeMs).coerceAtLeast(0L)

        lastCpuTimeMs = nowCpu
        lastWallTimeMs = nowWall

        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val percent = ((deltaCpu.toDouble() / (deltaWall * cores)) * 100.0).toInt()
        return percent.coerceIn(0, 100)
    }

    fun getNetworkActivityPercent(): Int {
        val currentBytes = getTotalTrafficBytes()
        val deltaKb = ((currentBytes - lastNetworkBytes).coerceAtLeast(0L)) / 1024L
        lastNetworkBytes = currentBytes
        // Умовна шкала: 500 КБ/с = 100%
        return ((deltaKb * 100) / 500).toInt().coerceIn(0, 100)
    }

    private fun getTotalTrafficBytes(): Long {
        val rx = TrafficStats.getTotalRxBytes()
        val tx = TrafficStats.getTotalTxBytes()
        if (rx == TrafficStats.UNSUPPORTED.toLong() || tx == TrafficStats.UNSUPPORTED.toLong()) {
            return 0L
        }
        return rx + tx
    }
}