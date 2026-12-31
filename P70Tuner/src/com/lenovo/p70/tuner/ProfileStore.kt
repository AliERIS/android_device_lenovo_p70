package com.lenovo.p70.tuner

import android.content.Context

/**
 * Persists user-applied CPU/GPU settings and Apply-on-Boot preference.
 */
object ProfileStore {

    private const val PREF_NAME = "p70_tuner_prefs"
    private const val KEY_APPLY_ON_BOOT = "apply_on_boot"
    private const val KEY_CPU_GOV = "cpu_gov"
    private const val KEY_CPU_MIN = "cpu_min"
    private const val KEY_CPU_MAX = "cpu_max"
    private const val KEY_CPU_SETSPEED = "cpu_setspeed"
    private const val KEY_HPS_MIN = "hps_min"
    private const val KEY_HPS_MAX = "hps_max"
    private const val KEY_GPU_MODE = "gpu_mode"
    private const val KEY_GPU_FREQ = "gpu_freq"
    private const val KEY_GPU_DVFS_PERIOD = "gpu_dvfs_period"
    private const val KEY_GPU_THR_MIN = "gpu_thr_min"
    private const val KEY_GPU_THR_MAX = "gpu_thr_max"

    data class SavedConfig(
        val applyOnBoot: Boolean,
        val cpuGov: String,
        val cpuMinKhz: Int,
        val cpuMaxKhz: Int,
        val cpuSetSpeedKhz: Int,
        val hpsMinCores: Int,
        val hpsMaxCores: Int,
        val gpuMode: SysfsController.GpuMode,
        val gpuFreqKhz: Int,
        val gpuDvfsPeriodMs: Int,
        val gpuThrMin: Int,
        val gpuThrMax: Int
    )

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun isApplyOnBootEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_APPLY_ON_BOOT, false)

    fun setApplyOnBootEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_APPLY_ON_BOOT, enabled).apply()
    }

    fun saveConfig(context: Context, config: SavedConfig) {
        prefs(context).edit()
            .putBoolean(KEY_APPLY_ON_BOOT, config.applyOnBoot)
            .putString(KEY_CPU_GOV, config.cpuGov)
            .putInt(KEY_CPU_MIN, config.cpuMinKhz)
            .putInt(KEY_CPU_MAX, config.cpuMaxKhz)
            .putInt(KEY_CPU_SETSPEED, config.cpuSetSpeedKhz)
            .putInt(KEY_HPS_MIN, config.hpsMinCores)
            .putInt(KEY_HPS_MAX, config.hpsMaxCores)
            .putString(KEY_GPU_MODE, config.gpuMode.name)
            .putInt(KEY_GPU_FREQ, config.gpuFreqKhz)
            .putInt(KEY_GPU_DVFS_PERIOD, config.gpuDvfsPeriodMs)
            .putInt(KEY_GPU_THR_MIN, config.gpuThrMin)
            .putInt(KEY_GPU_THR_MAX, config.gpuThrMax)
            .apply()
    }

    fun loadConfig(context: Context): SavedConfig? {
        val p = prefs(context)
        val gov = p.getString(KEY_CPU_GOV, null) ?: return null
        val modeName = p.getString(KEY_GPU_MODE, SysfsController.GpuMode.DYNAMIC.name)
        val gpuMode = runCatching {
            SysfsController.GpuMode.valueOf(modeName ?: SysfsController.GpuMode.DYNAMIC.name)
        }.getOrDefault(SysfsController.GpuMode.DYNAMIC)

        return SavedConfig(
            applyOnBoot = p.getBoolean(KEY_APPLY_ON_BOOT, false),
            cpuGov = gov,
            cpuMinKhz = p.getInt(KEY_CPU_MIN, 468000),
            cpuMaxKhz = p.getInt(KEY_CPU_MAX, 1690000),
            cpuSetSpeedKhz = p.getInt(KEY_CPU_SETSPEED, 1170000),
            hpsMinCores = p.getInt(KEY_HPS_MIN, 4),
            hpsMaxCores = p.getInt(KEY_HPS_MAX, 8),
            gpuMode = gpuMode,
            gpuFreqKhz = p.getInt(KEY_GPU_FREQ, 728000),
            gpuDvfsPeriodMs = p.getInt(KEY_GPU_DVFS_PERIOD, 16),
            gpuThrMin = p.getInt(KEY_GPU_THR_MIN, 25),
            gpuThrMax = p.getInt(KEY_GPU_THR_MAX, 45)
        )
    }
}
