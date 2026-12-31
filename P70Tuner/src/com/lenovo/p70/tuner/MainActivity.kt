package com.lenovo.p70.tuner

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.slider.RangeSlider
import com.google.android.material.slider.Slider
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private var cpuFreqsKhz: List<Int> = emptyList()
    private var gpuOpps: List<SysfsController.GpuOpp> = emptyList()

    private lateinit var cardStatus: MaterialCardView
    private lateinit var tvStatusBanner: TextView
    private lateinit var tvLiveCpu: TextView
    private lateinit var tvLiveCpuSub: TextView
    private lateinit var tvLiveGpu: TextView
    private lateinit var tvLiveGpuSub: TextView
    private lateinit var tvLiveCores: TextView

    private lateinit var ddCpuGovernor: AutoCompleteTextView
    private lateinit var tvCpuMinLabel: TextView
    private lateinit var sliderCpuMin: Slider
    private lateinit var tvCpuMaxLabel: TextView
    private lateinit var sliderCpuMax: Slider
    private lateinit var layoutCpuUserspace: LinearLayout
    private lateinit var tvCpuSetSpeedLabel: TextView
    private lateinit var sliderCpuSetSpeed: Slider
    private lateinit var tvCpuCoresLabel: TextView
    private lateinit var sliderCpuCores: RangeSlider

    private lateinit var ddGpuMode: AutoCompleteTextView
    private lateinit var tvGpuFreqLabel: TextView
    private lateinit var sliderGpuFreq: Slider
    private lateinit var layoutGpuDvfsTunables: LinearLayout
    private lateinit var etGpuDvfsPeriod: TextInputEditText
    private lateinit var etGpuThrMin: TextInputEditText
    private lateinit var etGpuThrMax: TextInputEditText
    private lateinit var switchApplyOnBoot: MaterialSwitch

    private var suppressSliderSync = false

    private val telemetryRunnable = object : Runnable {
        override fun run() {
            refreshTelemetry()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupInsets()
        bindViews()
        setupListeners()
        loadInitialState()
    }

    override fun onResume() {
        super.onResume()
        handler.post(telemetryRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(telemetryRunnable)
    }

    private fun setupInsets() {
        val root = findViewById<View>(R.id.rootCoordinator)
        val appBar = findViewById<AppBarLayout>(R.id.appBar)
        val scroll = findViewById<View>(R.id.scrollView)
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            appBar.setPadding(bars.left, bars.top, bars.right, 0)
            scroll.setPadding(
                scroll.paddingLeft,
                scroll.paddingTop,
                scroll.paddingRight,
                bars.bottom + 24
            )
            insets
        }
    }

    private fun bindViews() {
        cardStatus = findViewById(R.id.cardStatus)
        tvStatusBanner = findViewById(R.id.tvStatusBanner)
        tvLiveCpu = findViewById(R.id.tvLiveCpu)
        tvLiveCpuSub = findViewById(R.id.tvLiveCpuSub)
        tvLiveGpu = findViewById(R.id.tvLiveGpu)
        tvLiveGpuSub = findViewById(R.id.tvLiveGpuSub)
        tvLiveCores = findViewById(R.id.tvLiveCores)

        ddCpuGovernor = findViewById(R.id.ddCpuGovernor)
        tvCpuMinLabel = findViewById(R.id.tvCpuMinLabel)
        sliderCpuMin = findViewById(R.id.sliderCpuMin)
        tvCpuMaxLabel = findViewById(R.id.tvCpuMaxLabel)
        sliderCpuMax = findViewById(R.id.sliderCpuMax)
        layoutCpuUserspace = findViewById(R.id.layoutCpuUserspace)
        tvCpuSetSpeedLabel = findViewById(R.id.tvCpuSetSpeedLabel)
        sliderCpuSetSpeed = findViewById(R.id.sliderCpuSetSpeed)
        tvCpuCoresLabel = findViewById(R.id.tvCpuCoresLabel)
        sliderCpuCores = findViewById(R.id.sliderCpuCores)
        sliderCpuCores.values = listOf(4f, 8f)

        ddGpuMode = findViewById(R.id.ddGpuMode)
        tvGpuFreqLabel = findViewById(R.id.tvGpuFreqLabel)
        sliderGpuFreq = findViewById(R.id.sliderGpuFreq)
        layoutGpuDvfsTunables = findViewById(R.id.layoutGpuDvfsTunables)
        etGpuDvfsPeriod = findViewById(R.id.etGpuDvfsPeriod)
        etGpuThrMin = findViewById(R.id.etGpuThrMin)
        etGpuThrMax = findViewById(R.id.etGpuThrMax)
        switchApplyOnBoot = findViewById(R.id.switchApplyOnBoot)
    }

    private fun setupListeners() {
        ddCpuGovernor.setOnItemClickListener { _, _, _, _ ->
            updateUserspaceVisibility()
        }

        sliderCpuMin.addOnChangeListener { _, value, fromUser ->
            if (suppressSliderSync) return@addOnChangeListener
            if (fromUser && value > sliderCpuMax.value) {
                suppressSliderSync = true
                sliderCpuMax.value = value
                suppressSliderSync = false
            }
            updateCpuLabels()
        }

        sliderCpuMax.addOnChangeListener { _, value, fromUser ->
            if (suppressSliderSync) return@addOnChangeListener
            if (fromUser && value < sliderCpuMin.value) {
                suppressSliderSync = true
                sliderCpuMin.value = value
                suppressSliderSync = false
            }
            updateCpuLabels()
        }

        sliderCpuSetSpeed.addOnChangeListener { _, _, _ -> updateCpuLabels() }

        sliderCpuCores.addOnChangeListener { slider, _, _ ->
            val v = slider.values
            if (v.size >= 2) {
                tvCpuCoresLabel.text = "Aktif Çekirdek Sınırı (HPS): Min ${v[0].toInt()} / Maks ${v[1].toInt()}"
            }
        }

        ddGpuMode.setOnItemClickListener { _, _, _, _ ->
            updateGpuControlsForMode()
        }

        sliderGpuFreq.addOnChangeListener { _, _, _ -> updateGpuLabels() }

        findViewById<MaterialButton>(R.id.btnProfilePowersave).setOnClickListener {
            applyPreset(Preset.POWERSAVE)
        }
        findViewById<MaterialButton>(R.id.btnProfileBalanced).setOnClickListener {
            applyPreset(Preset.BALANCED)
        }
        findViewById<MaterialButton>(R.id.btnProfilePerformance).setOnClickListener {
            applyPreset(Preset.PERFORMANCE)
        }

        switchApplyOnBoot.setOnCheckedChangeListener { _, isChecked ->
            ProfileStore.setApplyOnBootEnabled(this, isChecked)
        }

        findViewById<MaterialButton>(R.id.btnRefresh).setOnClickListener {
            loadInitialState()
            refreshTelemetry()
        }

        findViewById<MaterialButton>(R.id.btnApply).setOnClickListener {
            applyCurrentUiSettings()
        }
    }

    private fun loadInitialState() {
        val cpu = SysfsController.readCpuState()
        val gpu = SysfsController.readGpuState()

        cpuFreqsKhz = cpu.availableFreqsKhz
        gpuOpps = gpu.availableOpps

        val govAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            cpu.availableGovs
        )
        ddCpuGovernor.setAdapter(govAdapter)
        ddCpuGovernor.setText(cpu.governor, false)

        val cpuMaxIdx = (cpuFreqsKhz.size - 1).coerceAtLeast(1).toFloat()
        suppressSliderSync = true
        sliderCpuMin.valueFrom = 0f
        sliderCpuMin.valueTo = cpuMaxIdx
        sliderCpuMin.value = indexOfNearest(cpuFreqsKhz, cpu.minFreqKhz).toFloat()

        sliderCpuMax.valueFrom = 0f
        sliderCpuMax.valueTo = cpuMaxIdx
        sliderCpuMax.value = indexOfNearest(cpuFreqsKhz, cpu.maxFreqKhz).toFloat()

        sliderCpuSetSpeed.valueFrom = 0f
        sliderCpuSetSpeed.valueTo = cpuMaxIdx
        sliderCpuSetSpeed.value = indexOfNearest(cpuFreqsKhz, cpu.setSpeedKhz).toFloat()

        sliderCpuCores.values = listOf(cpu.hpsMinCores.toFloat(), cpu.hpsMaxCores.toFloat())
        suppressSliderSync = false

        val gpuModes = SysfsController.GpuMode.values().map { it.label }
        val gpuAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            gpuModes
        )
        ddGpuMode.setAdapter(gpuAdapter)
        val curGpuMode = gpu.mode
        ddGpuMode.setText(curGpuMode.label, false)

        val gpuMaxIdx = (gpuOpps.size - 1).coerceAtLeast(1).toFloat()
        val selectedGpuKhz = gpu.fixedFreqKhz ?: gpu.maxCapFreqKhz ?: gpuOpps.last().freqKhz
        sliderGpuFreq.valueFrom = 0f
        sliderGpuFreq.valueTo = gpuMaxIdx
        sliderGpuFreq.value = indexOfNearest(gpuOpps.map { it.freqKhz }, selectedGpuKhz).toFloat()

        etGpuDvfsPeriod.setText(gpu.dvfsPeriodMs.toString())
        etGpuThrMin.setText(gpu.dvfsThrMin.toString())
        etGpuThrMax.setText(gpu.dvfsThrMax.toString())

        switchApplyOnBoot.isChecked = ProfileStore.isApplyOnBootEnabled(this)

        updateUserspaceVisibility()
        updateCpuLabels()
        updateGpuControlsForMode()
        updateGpuLabels()
        refreshTelemetry()
    }

    private fun refreshTelemetry() {
        val cpu = SysfsController.readCpuState()
        val gpu = SysfsController.readGpuState()

        val cpuTempStr = cpu.cpuTempC?.let { String.format("%.1f°C", it) } ?: "-°C"
        tvLiveCpu.text = "${cpu.curFreqKhz / 1000} MHz"
        tvLiveCpuSub.text = "${cpu.governor} • $cpuTempStr"

        val gpuTempStr = gpu.pmicTempC?.let { String.format("%.1f°C", it) } ?: "-°C"
        tvLiveGpu.text = "${gpu.curFreqKhz / 1000} MHz"
        tvLiveGpuSub.text = "${gpu.curVoltUv / 100} mV • ${gpu.utilizationSummary} • $gpuTempStr"

        tvLiveCores.text = "Çevrimiçi Çekirdekler: ${cpu.onlineCores} (HPS ${cpu.hpsMinCores}-${cpu.hpsMaxCores})"
    }

    private fun updateUserspaceVisibility() {
        val isUserspace = ddCpuGovernor.text.toString() == "userspace"
        layoutCpuUserspace.visibility = if (isUserspace) View.VISIBLE else View.GONE
    }

    private fun updateCpuLabels() {
        if (cpuFreqsKhz.isEmpty()) return
        val minKhz = cpuFreqsKhz[sliderCpuMin.value.toInt().coerceIn(cpuFreqsKhz.indices)]
        val maxKhz = cpuFreqsKhz[sliderCpuMax.value.toInt().coerceIn(cpuFreqsKhz.indices)]
        val setKhz = cpuFreqsKhz[sliderCpuSetSpeed.value.toInt().coerceIn(cpuFreqsKhz.indices)]
        tvCpuMinLabel.text = "Minimum Frekans: ${minKhz / 1000} MHz"
        tvCpuMaxLabel.text = "Maksimum Frekans: ${maxKhz / 1000} MHz"
        tvCpuSetSpeedLabel.text = "Sabit Hedef Frekans: ${setKhz / 1000} MHz"
        val cores = sliderCpuCores.values
        if (cores.size >= 2) {
            tvCpuCoresLabel.text = "Aktif Çekirdek Sınırı (HPS): Min ${cores[0].toInt()} / Maks ${cores[1].toInt()}"
        }
    }

    private fun updateGpuControlsForMode() {
        val mode = SysfsController.GpuMode.fromLabel(ddGpuMode.text.toString())
        when (mode) {
            SysfsController.GpuMode.DYNAMIC -> {
                sliderGpuFreq.isEnabled = true
                layoutGpuDvfsTunables.visibility = View.VISIBLE
            }
            SysfsController.GpuMode.FIXED -> {
                sliderGpuFreq.isEnabled = true
                layoutGpuDvfsTunables.visibility = View.GONE
            }
            SysfsController.GpuMode.PERFORMANCE -> {
                sliderGpuFreq.value = sliderGpuFreq.valueTo
                sliderGpuFreq.isEnabled = false
                layoutGpuDvfsTunables.visibility = View.GONE
            }
            SysfsController.GpuMode.POWERSAVE -> {
                sliderGpuFreq.value = 0f
                sliderGpuFreq.isEnabled = false
                layoutGpuDvfsTunables.visibility = View.GONE
            }
        }
        updateGpuLabels()
    }

    private fun updateGpuLabels() {
        if (gpuOpps.isEmpty()) return
        val opp = gpuOpps[sliderGpuFreq.value.toInt().coerceIn(gpuOpps.indices)]
        val mode = SysfsController.GpuMode.fromLabel(ddGpuMode.text.toString())
        val prefix = if (mode == SysfsController.GpuMode.DYNAMIC) {
            "Maksimum DVFS Frekansı"
        } else {
            "Sabit GPU Frekansı"
        }
        tvGpuFreqLabel.text = "$prefix: ${opp.freqMhz} MHz (${opp.voltMv} mV)"
    }

    private enum class Preset { POWERSAVE, BALANCED, PERFORMANCE }

    private fun applyPreset(preset: Preset) {
        if (cpuFreqsKhz.isEmpty() || gpuOpps.isEmpty()) return
        suppressSliderSync = true
        when (preset) {
            Preset.POWERSAVE -> {
                ddCpuGovernor.setText("interactive", false)
                sliderCpuMin.value = 0f
                sliderCpuMax.value = indexOfNearest(cpuFreqsKhz, 1170000).toFloat()
                sliderCpuCores.values = listOf(2f, 4f)
                ddGpuMode.setText(SysfsController.GpuMode.POWERSAVE.label, false)
            }
            Preset.BALANCED -> {
                ddCpuGovernor.setText("interactive", false)
                sliderCpuMin.value = 0f
                sliderCpuMax.value = (cpuFreqsKhz.size - 1).toFloat()
                sliderCpuCores.values = listOf(4f, 8f)
                ddGpuMode.setText(SysfsController.GpuMode.DYNAMIC.label, false)
                sliderGpuFreq.value = (gpuOpps.size - 1).toFloat()
                etGpuDvfsPeriod.setText("16")
                etGpuThrMin.setText("25")
                etGpuThrMax.setText("45")
            }
            Preset.PERFORMANCE -> {
                ddCpuGovernor.setText("performance", false)
                sliderCpuMin.value = (cpuFreqsKhz.size - 1).toFloat()
                sliderCpuMax.value = (cpuFreqsKhz.size - 1).toFloat()
                sliderCpuCores.values = listOf(8f, 8f)
                ddGpuMode.setText(SysfsController.GpuMode.PERFORMANCE.label, false)
            }
        }
        suppressSliderSync = false
        updateUserspaceVisibility()
        updateCpuLabels()
        updateGpuControlsForMode()
        applyCurrentUiSettings()
    }

    private fun applyCurrentUiSettings() {
        if (cpuFreqsKhz.isEmpty() || gpuOpps.isEmpty()) return
        val gov = ddCpuGovernor.text.toString().ifBlank { "interactive" }
        val minKhz = cpuFreqsKhz[sliderCpuMin.value.toInt().coerceIn(cpuFreqsKhz.indices)]
        val maxKhz = cpuFreqsKhz[sliderCpuMax.value.toInt().coerceIn(cpuFreqsKhz.indices)]
        val setSpeedKhz = cpuFreqsKhz[sliderCpuSetSpeed.value.toInt().coerceIn(cpuFreqsKhz.indices)]
        val cores = sliderCpuCores.values
        val hpsMin = cores[0].toInt()
        val hpsMax = cores[1].toInt()

        val gpuMode = SysfsController.GpuMode.fromLabel(ddGpuMode.text.toString())
        val gpuFreqKhz = gpuOpps[sliderGpuFreq.value.toInt().coerceIn(gpuOpps.indices)].freqKhz
        val dvfsPeriod = etGpuDvfsPeriod.text?.toString()?.toIntOrNull() ?: 16
        val thrMin = etGpuThrMin.text?.toString()?.toIntOrNull() ?: 25
        val thrMax = etGpuThrMax.text?.toString()?.toIntOrNull() ?: 45

        val cpuResult = SysfsController.applyCpuSettings(
            governor = gov,
            minFreqKhz = minKhz,
            maxFreqKhz = maxKhz,
            userspaceFreqKhz = setSpeedKhz,
            hpsMinCores = hpsMin,
            hpsMaxCores = hpsMax
        )
        val gpuResult = SysfsController.applyGpuSettings(
            mode = gpuMode,
            targetFreqKhz = gpuFreqKhz,
            dvfsPeriodMs = dvfsPeriod,
            dvfsThrMax = thrMax,
            dvfsThrMin = thrMin,
            availableOpps = gpuOpps
        )

        val allErrors = cpuResult.errors + gpuResult.errors
        if (allErrors.isEmpty()) {
            ProfileStore.saveConfig(
                this,
                ProfileStore.SavedConfig(
                    applyOnBoot = switchApplyOnBoot.isChecked,
                    cpuGov = gov,
                    cpuMinKhz = minKhz,
                    cpuMaxKhz = maxKhz,
                    cpuSetSpeedKhz = setSpeedKhz,
                    hpsMinCores = hpsMin,
                    hpsMaxCores = hpsMax,
                    gpuMode = gpuMode,
                    gpuFreqKhz = gpuFreqKhz,
                    gpuDvfsPeriodMs = dvfsPeriod,
                    gpuThrMin = thrMin,
                    gpuThrMax = thrMax
                )
            )
            cardStatus.visibility = View.GONE
            Snackbar.make(findViewById(R.id.rootCoordinator), "Ayarlar uygulandı", Snackbar.LENGTH_SHORT).show()
        } else {
            cardStatus.visibility = View.VISIBLE
            tvStatusBanner.text = "Bazı düğümlere yazılamadı:\n${allErrors.joinToString("\n")}"
        }
        refreshTelemetry()
    }

    private fun indexOfNearest(values: List<Int>, target: Int): Int {
        if (values.isEmpty()) return 0
        var bestIdx = 0
        var bestDiff = Int.MAX_VALUE
        values.forEachIndexed { idx, v ->
            val diff = kotlin.math.abs(v - target)
            if (diff < bestDiff) {
                bestDiff = diff
                bestIdx = idx
            }
        }
        return bestIdx
    }
}
