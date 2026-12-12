package com.hossain.scenex.root

object HardwareController {
    private const val CHARGER_AIC_DISABLE = "/sys/devices/platform/charger/tran_aichg_disable_charger"
    private const val CHARGER_CUSTOM_DISABLE = "/sys/devices/platform/charger/tran_custom_disable_charger"
    private const val CHARGER_SET_CURRENT = "/sys/devices/platform/charger/tran_set_current"

    private const val BAT_STATUS = "/sys/class/power_supply/battery/status"
    private const val BAT_CAPACITY = "/sys/class/power_supply/battery/capacity"
    private const val BAT_TEMP = "/sys/class/power_supply/battery/temp"
    private const val BAT_CURRENT = "/sys/class/power_supply/battery/current_now"
    private const val BAT_VOLTAGE = "/sys/class/power_supply/battery/voltage_now"

    private const val GPU_OPP_FREQ = "/sys/devices/platform/soc/13ffb000.gpufreq/gpufreq_opp_freq"
    private const val GPU_POWER_LIMITED = "/sys/devices/platform/soc/13ffb000.gpufreq/gpufreq_power_limited"
    private const val GPU_PT_IDX = "/sys/devices/platform/gpu-power-throttling/gpu_pt_table_idx"
    private const val GPU_MODIFY_FREQ = "/sys/devices/platform/gpu-power-throttling/modify_gpu_throttle_freq"

    fun getCpuSummary(): String {
        val cmd = """
            for p in /sys/devices/system/cpu/cpufreq/policy*; do
              [ -d "${'$'}p" ] || continue
              n=${'$'}(basename "${'$'}p")
              g=${'$'}(cat "${'$'}p/scaling_governor" 2>/dev/null)
              c=${'$'}(cat "${'$'}p/scaling_cur_freq" 2>/dev/null)
              mx=${'$'}(cat "${'$'}p/scaling_max_freq" 2>/dev/null)
              echo "${'$'}n | gov=${'$'}g | cur=${'$'}c | max=${'$'}mx"
            done
        """.trimIndent()
        return RootShell.exec(cmd)
    }

    fun setCpuMaxFreq(policy: String, freqKhz: String): Boolean {
        val path = "/sys/devices/system/cpu/cpufreq/$policy/scaling_max_freq"
        return RootShell.writeFile(path, freqKhz)
    }

    fun setCpuGovernor(policy: String, governor: String): Boolean {
        val path = "/sys/devices/system/cpu/cpufreq/$policy/scaling_governor"
        return RootShell.writeFile(path, governor)
    }

    fun getGpuSummary(): String {
        val opp = RootShell.readFile(GPU_OPP_FREQ)
        val lim = RootShell.readFile(GPU_POWER_LIMITED)
        val pt = RootShell.readFile(GPU_PT_IDX)
        val mod = RootShell.readFile(GPU_MODIFY_FREQ)
        return "OPP: $opp | Limited: $lim | PT_Idx: $pt | ModFreq: $mod"
    }

    fun setGpuThrottleIdx(idx: String): Boolean {
        return RootShell.writeFile(GPU_PT_IDX, idx)
    }

    fun getBatteryAndChargerSummary(): String {
        val status = RootShell.readFile(BAT_STATUS)
        val cap = RootShell.readFile(BAT_CAPACITY)
        val tempRaw = RootShell.readFile(BAT_TEMP).toDoubleOrNull() ?: 0.0
        val tempC = String.format("%.1f", tempRaw / 10.0)
        val cur = RootShell.readFile(BAT_CURRENT)
        val volt = RootShell.readFile(BAT_VOLTAGE)
        val aic = RootShell.readFile(CHARGER_AIC_DISABLE)
        val cust = RootShell.readFile(CHARGER_CUSTOM_DISABLE)
        return "Status: $status ($cap%) | Temp: ${tempC}C | Current: ${cur}uA | Volt: ${volt}uV | AIC_Disable: $aic | Custom_Disable: $cust"
    }

    fun setChargingDisabled(disable: Boolean): Boolean {
        val v = if (disable) "1" else "0"
        val r1 = RootShell.writeFile(CHARGER_AIC_DISABLE, v)
        val r2 = RootShell.writeFile(CHARGER_CUSTOM_DISABLE, v)
        return r1 || r2
    }

    fun setChargeCurrent(maOrValue: String): Boolean {
        return RootShell.writeFile(CHARGER_SET_CURRENT, maOrValue)
    }

    fun getThermalSummary(): String {
        val cmd = """
            for z in /sys/class/thermal/thermal_zone*; do
              [ -d "${'$'}z" ] || continue
              t=${'$'}(cat "${'$'}z/temp" 2>/dev/null)
              tp=${'$'}(cat "${'$'}z/type" 2>/dev/null)
              case "${'$'}tp" in
                *battery*|*soc*|*gpu*|*cpu*)
                  [ -n "${'$'}t" ] && echo "${'$'}tp: ${'$'}t"
                ;;
              esac
            done | head -n 8
        """.trimIndent()
        return RootShell.exec(cmd)
    }
}
