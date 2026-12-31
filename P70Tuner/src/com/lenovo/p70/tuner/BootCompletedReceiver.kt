package com.lenovo.p70.tuner

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Re-applies saved CPU/GPU configuration after device boot if enabled by user.
 */
class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        if (!ProfileStore.isApplyOnBootEnabled(context)) return

        val cfg = ProfileStore.loadConfig(context) ?: return
        val opps = SysfsController.readGpuOpps()

        val cpuRes = SysfsController.applyCpuSettings(
            governor = cfg.cpuGov,
            minFreqKhz = cfg.cpuMinKhz,
            maxFreqKhz = cfg.cpuMaxKhz,
            userspaceFreqKhz = cfg.cpuSetSpeedKhz,
            hpsMinCores = cfg.hpsMinCores,
            hpsMaxCores = cfg.hpsMaxCores
        )
        val gpuRes = SysfsController.applyGpuSettings(
            mode = cfg.gpuMode,
            targetFreqKhz = cfg.gpuFreqKhz,
            dvfsPeriodMs = cfg.gpuDvfsPeriodMs,
            dvfsThrMax = cfg.gpuThrMax,
            dvfsThrMin = cfg.gpuThrMin,
            availableOpps = opps
        )
        if (!cpuRes.success || !gpuRes.success) {
            Log.w(TAG, "Boot apply errors: ${(cpuRes.errors + gpuRes.errors).joinToString("; ")}")
        } else {
            Log.i(TAG, "Applied saved P70 Tuner config on boot")
        }
    }

    companion object {
        private const val TAG = "P70TunerBoot"
    }
}
