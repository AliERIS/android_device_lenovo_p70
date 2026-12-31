package com.lenovo.p70.tuner

import java.io.File

/**
 * Direct sysfs/procfs hardware controller for MT6752 CPU & Mali-T760 GPU tuning.
 */
object SysfsController {

    private const val CPUFREQ_DIR = "/sys/devices/system/cpu/cpu0/cpufreq"
    private const val CPU_AVAIL_FREQS = "$CPUFREQ_DIR/scaling_available_frequencies"
    private const val CPU_AVAIL_GOVS = "$CPUFREQ_DIR/scaling_available_governors"
    private const val CPU_CUR_FREQ = "$CPUFREQ_DIR/scaling_cur_freq"
    private const val CPU_MIN_FREQ = "$CPUFREQ_DIR/scaling_min_freq"
    private const val CPU_MAX_FREQ = "$CPUFREQ_DIR/scaling_max_freq"
    private const val CPU_GOV = "$CPUFREQ_DIR/scaling_governor"
    private const val CPU_SETSPEED = "$CPUFREQ_DIR/scaling_setspeed"
    private const val CPU_ONLINE = "/sys/devices/system/cpu/online"
    private const val HPS_MIN_CORES = "/proc/hps/num_base_perf_serv"
    private const val HPS_MAX_CORES = "/proc/hps/num_limit_power_serv"

    private const val GPU_OPP_DUMP = "/proc/gpufreq/gpufreq_opp_dump"
    private const val GPU_OPP_FREQ = "/proc/gpufreq/gpufreq_opp_freq"
    private const val GPU_OPP_MAX_FREQ = "/proc/gpufreq/gpufreq_opp_max_freq"
    private const val GPU_VAR_DUMP = "/proc/gpufreq/gpufreq_var_dump"
    private const val MALI_DVFS_ENABLE = "/proc/mali/dvfs_enable"
    private const val MALI_DVFS_FREQ = "/proc/mali/dvfs_freq"
    private const val MALI_DVFS_THR = "/proc/mali/dvfs_threshold"
    private const val MALI_FREQ = "/proc/mali/frequency"
    private const val MALI_UTIL = "/proc/mali/utilization"

    enum class GpuMode(val label: String) {
        DYNAMIC("Dinamik (DVFS)"),
        FIXED("Sabit Frekans (Manuel)"),
        PERFORMANCE("Performans (Sabit Maks)"),
        POWERSAVE("Güç Tasarrufu (Sabit Min)");

        companion object {
            fun fromLabel(label: String): GpuMode =
                values().firstOrNull { it.label == label } ?: DYNAMIC
        }
    }

    data class GpuOpp(val freqKhz: Int, val voltUv: Int) {
        val freqMhz: Int get() = freqKhz / 1000
        val voltMv: Int get() = voltUv / 100
    }

    data class CpuState(
        val availableFreqsKhz: List<Int>,
        val availableGovs: List<String>,
        val curFreqKhz: Int,
        val minFreqKhz: Int,
        val maxFreqKhz: Int,
        val governor: String,
        val setSpeedKhz: Int,
        val onlineCores: String,
        val hpsMinCores: Int,
        val hpsMaxCores: Int,
        val cpuTempC: Float?
    )

    data class GpuState(
        val availableOpps: List<GpuOpp>,
        val curFreqKhz: Int,
        val curVoltUv: Int,
        val dvfsEnabled: Boolean,
        val fixedFreqKhz: Int?,
        val maxCapFreqKhz: Int?,
        val dvfsPeriodMs: Int,
        val dvfsThrMax: Int,
        val dvfsThrMin: Int,
        val utilizationSummary: String,
        val pmicTempC: Float?
    ) {
        val mode: GpuMode
            get() {
                val minOpp = availableOpps.firstOrNull()?.freqKhz
                val maxOpp = availableOpps.lastOrNull()?.freqKhz
                return when {
                    fixedFreqKhz != null && maxOpp != null && fixedFreqKhz == maxOpp ->
                        GpuMode.PERFORMANCE
                    fixedFreqKhz != null && minOpp != null && fixedFreqKhz == minOpp ->
                        GpuMode.POWERSAVE
                    fixedFreqKhz != null -> GpuMode.FIXED
                    else -> GpuMode.DYNAMIC
                }
            }
    }

    data class ApplyResult(val success: Boolean, val errors: List<String>)

    private var cachedCpuThermalPath: String? = null
    private var cachedPmicThermalPath: String? = null

    fun readFile(path: String): String? = runCatching {
        File(path).readText().trim()
    }.getOrNull()

    fun writeFile(path: String, value: String): String? {
        return try {
            File(path).writeText("$value\n")
            null
        } catch (e: Exception) {
            "$path: ${e.message}"
        }
    }

    private fun resolveThermalZonePath(targetType: String): String? {
        val thermalDir = File("/sys/class/thermal")
        val zones = thermalDir.listFiles { f -> f.name.startsWith("thermal_zone") } ?: return null
        for (zone in zones) {
            val type = readFile("${zone.absolutePath}/type")
            if (type == targetType) {
                return "${zone.absolutePath}/temp"
            }
        }
        return null
    }

    private fun readTempCelsius(cachedPath: String?, zoneType: String): Pair<String?, Float?> {
        val path = cachedPath ?: resolveThermalZonePath(zoneType)
        val raw = path?.let { readFile(it)?.toIntOrNull() }
        val tempC = raw?.let { if (it > -100000) it / 1000f else null }
        return path to tempC
    }

    fun readCpuState(): CpuState {
        val freqs = (readFile(CPU_AVAIL_FREQS) ?: "468000 702000 936000 1170000 1287000 1417000 1560000 1690000")
            .split(Regex("\\s+"))
            .mapNotNull { it.toIntOrNull() }
            .distinct()
            .sorted()

        val govs = (readFile(CPU_AVAIL_GOVS) ?: "interactive ondemand hotplug userspace powersave performance")
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }

        val minFreq = readFile(CPU_MIN_FREQ)?.toIntOrNull() ?: freqs.first()
        val maxFreq = readFile(CPU_MAX_FREQ)?.toIntOrNull() ?: freqs.last()
        val curFreq = readFile(CPU_CUR_FREQ)?.toIntOrNull() ?: minFreq
        val gov = readFile(CPU_GOV) ?: "interactive"
        val setSpeed = readFile(CPU_SETSPEED)?.toIntOrNull() ?: maxFreq
        val online = readFile(CPU_ONLINE) ?: "0-3"
        val hpsMin = readFile(HPS_MIN_CORES)?.toIntOrNull()?.coerceIn(1, 8) ?: 4
        val hpsMax = readFile(HPS_MAX_CORES)?.toIntOrNull()?.coerceIn(1, 8) ?: 8
        val (resolvedCpuPath, cpuTemp) = readTempCelsius(cachedCpuThermalPath, "mtktscpu")
        cachedCpuThermalPath = resolvedCpuPath

        return CpuState(
            availableFreqsKhz = freqs,
            availableGovs = govs,
            curFreqKhz = curFreq,
            minFreqKhz = minFreq,
            maxFreqKhz = maxFreq,
            governor = gov,
            setSpeedKhz = setSpeed,
            onlineCores = online,
            hpsMinCores = hpsMin,
            hpsMaxCores = hpsMax,
            cpuTempC = cpuTemp
        )
    }

    fun readGpuOpps(): List<GpuOpp> {
        val raw = readFile(GPU_OPP_DUMP).orEmpty()
        val regex = Regex("""freq\s*=\s*(\d+),\s*volt\s*=\s*(\d+)""")
        val parsed = regex.findAll(raw).map { m ->
            GpuOpp(m.groupValues[1].toInt(), m.groupValues[2].toInt())
        }.toList().sortedBy { it.freqKhz }
        if (parsed.isNotEmpty()) return parsed
        return listOf(
            GpuOpp(312000, 99375),
            GpuOpp(416000, 99375),
            GpuOpp(520000, 100000),
            GpuOpp(598000, 101875),
            GpuOpp(650000, 102500),
            GpuOpp(728000, 102500)
        )
    }

    fun readGpuState(): GpuState {
        val opps = readGpuOpps()
        val maliFreqRaw = readFile(MALI_FREQ).orEmpty()
        val varDump = readFile(GPU_VAR_DUMP).orEmpty()

        val curFreq = Regex("""(\d+)\(kHz\)""").find(maliFreqRaw)?.groupValues?.get(1)?.toIntOrNull()
            ?: Regex("""g_cur_gpu_freq\s*=\s*(\d+)""").find(varDump)?.groupValues?.get(1)?.toIntOrNull()
            ?: opps.first().freqKhz

        val curVolt = Regex("""g_cur_gpu_volt\s*=\s*(\d+)""").find(varDump)?.groupValues?.get(1)?.toIntOrNull()
            ?: opps.firstOrNull { it.freqKhz == curFreq }?.voltUv
            ?: 100000

        val dvfsEn = Regex("""dvfs_enabled:\s*(\d+)""")
            .find(readFile(MALI_DVFS_ENABLE).orEmpty())?.groupValues?.get(1)?.toIntOrNull() == 1

        val fixedFreq = Regex("""freq\s*=\s*(\d+)""")
            .find(readFile(GPU_OPP_FREQ).orEmpty())?.groupValues?.get(1)?.toIntOrNull()

        val maxCapFreq = Regex("""freq\s*=\s*(\d+)""")
            .find(readFile(GPU_OPP_MAX_FREQ).orEmpty())?.groupValues?.get(1)?.toIntOrNull()

        val dvfsPeriod = Regex("""(\d+)\(ms\)""")
            .find(readFile(MALI_DVFS_FREQ).orEmpty())?.groupValues?.get(1)?.toIntOrNull() ?: 16

        val thrMatch = Regex("""max:(\d+)\s+min:(\d+)""").find(readFile(MALI_DVFS_THR).orEmpty())
        val thrMax = thrMatch?.groupValues?.get(1)?.toIntOrNull() ?: 45
        val thrMin = thrMatch?.groupValues?.get(2)?.toIntOrNull() ?: 25

        val utilRaw = readFile(MALI_UTIL).orEmpty()
        val cljsMatch = Regex("""gpu/cljs0/cljs1=(\d+/\d+/\d+)""").find(utilRaw)?.groupValues?.get(1)
        val utilSummary = cljsMatch?.let { "Yük(gpu/js0/js1): $it" } ?: "DVFS: ${if (dvfsEn) "Açık" else "Kapalı"}"

        val (resolvedPmicPath, pmicTemp) = readTempCelsius(cachedPmicThermalPath, "mtktspmic")
        cachedPmicThermalPath = resolvedPmicPath

        return GpuState(
            availableOpps = opps,
            curFreqKhz = curFreq,
            curVoltUv = curVolt,
            dvfsEnabled = dvfsEn,
            fixedFreqKhz = fixedFreq,
            maxCapFreqKhz = maxCapFreq,
            dvfsPeriodMs = dvfsPeriod,
            dvfsThrMax = thrMax,
            dvfsThrMin = thrMin,
            utilizationSummary = utilSummary,
            pmicTempC = pmicTemp
        )
    }

    fun applyCpuSettings(
        governor: String,
        minFreqKhz: Int,
        maxFreqKhz: Int,
        userspaceFreqKhz: Int?,
        hpsMinCores: Int,
        hpsMaxCores: Int
    ): ApplyResult {
        val errors = mutableListOf<String>()
        val safeMin = minOf(minFreqKhz, maxFreqKhz)
        val safeMax = maxOf(minFreqKhz, maxFreqKhz)

        writeFile(CPU_GOV, governor)?.let { errors.add(it) }

        val curMax = readFile(CPU_MAX_FREQ)?.toIntOrNull() ?: safeMax
        if (safeMin > curMax) {
            writeFile(CPU_MAX_FREQ, safeMax.toString())?.let { errors.add(it) }
            writeFile(CPU_MIN_FREQ, safeMin.toString())?.let { errors.add(it) }
        } else {
            writeFile(CPU_MIN_FREQ, safeMin.toString())?.let { errors.add(it) }
            writeFile(CPU_MAX_FREQ, safeMax.toString())?.let { errors.add(it) }
        }

        if (governor == "userspace" && userspaceFreqKhz != null) {
            val clamped = userspaceFreqKhz.coerceIn(safeMin, safeMax)
            writeFile(CPU_SETSPEED, clamped.toString())?.let { errors.add(it) }
        }

        val safeCoreMin = minOf(hpsMinCores, hpsMaxCores).coerceIn(1, 8)
        val safeCoreMax = maxOf(hpsMinCores, hpsMaxCores).coerceIn(1, 8)
        val curCoreMax = readFile(HPS_MAX_CORES)?.toIntOrNull() ?: 8
        if (safeCoreMin > curCoreMax) {
            writeFile(HPS_MAX_CORES, safeCoreMax.toString())?.let { errors.add(it) }
            writeFile(HPS_MIN_CORES, safeCoreMin.toString())?.let { errors.add(it) }
        } else {
            writeFile(HPS_MIN_CORES, safeCoreMin.toString())?.let { errors.add(it) }
            writeFile(HPS_MAX_CORES, safeCoreMax.toString())?.let { errors.add(it) }
        }

        return ApplyResult(errors.isEmpty(), errors)
    }

    fun applyGpuSettings(
        mode: GpuMode,
        targetFreqKhz: Int,
        dvfsPeriodMs: Int,
        dvfsThrMax: Int,
        dvfsThrMin: Int,
        availableOpps: List<GpuOpp>
    ): ApplyResult {
        val errors = mutableListOf<String>()
        val minOpp = availableOpps.firstOrNull()?.freqKhz ?: 312000
        val maxOpp = availableOpps.lastOrNull()?.freqKhz ?: 728000

        when (mode) {
            GpuMode.DYNAMIC -> {
                writeFile(GPU_OPP_FREQ, "0")?.let { errors.add(it) }
                writeFile(MALI_DVFS_ENABLE, "1")?.let { errors.add(it) }
                val capVal = if (targetFreqKhz >= maxOpp) "0" else targetFreqKhz.toString()
                writeFile(GPU_OPP_MAX_FREQ, capVal)?.let { errors.add(it) }
                val safePeriod = dvfsPeriodMs.coerceIn(5, 500)
                val safeMinThr = dvfsThrMin.coerceIn(1, 95)
                val safeMaxThr = maxOf(dvfsThrMax, safeMinThr + 1).coerceIn(2, 100)
                writeFile(MALI_DVFS_FREQ, safePeriod.toString())?.let { errors.add(it) }
                writeFile(MALI_DVFS_THR, "$safeMaxThr $safeMinThr")?.let { errors.add(it) }
            }
            GpuMode.PERFORMANCE -> {
                writeFile(GPU_OPP_MAX_FREQ, "0")?.let { errors.add(it) }
                writeFile(MALI_DVFS_ENABLE, "0")?.let { errors.add(it) }
                writeFile(GPU_OPP_FREQ, maxOpp.toString())?.let { errors.add(it) }
            }
            GpuMode.POWERSAVE -> {
                writeFile(GPU_OPP_MAX_FREQ, "0")?.let { errors.add(it) }
                writeFile(MALI_DVFS_ENABLE, "0")?.let { errors.add(it) }
                writeFile(GPU_OPP_FREQ, minOpp.toString())?.let { errors.add(it) }
            }
            GpuMode.FIXED -> {
                writeFile(GPU_OPP_MAX_FREQ, "0")?.let { errors.add(it) }
                writeFile(MALI_DVFS_ENABLE, "0")?.let { errors.add(it) }
                writeFile(GPU_OPP_FREQ, targetFreqKhz.toString())?.let { errors.add(it) }
            }
        }

        return ApplyResult(errors.isEmpty(), errors)
    }
}
