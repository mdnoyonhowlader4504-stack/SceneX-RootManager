package com.hossain.scenex.root

import android.content.Context
import java.io.File

data class TelemetrySnapshot(
    val rootGranted: Boolean = false,
    val littleMhz: String = "--",
    val bigMhz: String = "--",
    val maxTempC: String = "--",
    val batteryPct: String = "--",
    val currentMa: String = "--",
    val fpsText: String = "--",
    val activeGovernor: String = "schedutil",
    val rawLog: String = ""
)

object SystemProbe {
    private fun readFirstValid(paths: List<String>): String? {
        for (p in paths) {
            runCatching {
                val f = File(p)
                if (f.exists() && f.canRead()) {
                    val v = f.readText().trim()
                    if (v.isNotEmpty() && v != "0") return v
                }
            }
        }
        return null
    }

    private fun readRootFile(path: String): String? = runCatching {
        val proc = Runtime.getRuntime().exec(arrayOf("su", "-c", "[ -r \"$path\" ] && cat \"$path\""))
        val out = proc.inputStream.bufferedReader().readText().trim()
        proc.waitFor()
        out.ifEmpty { null }
    }.getOrNull()

    fun checkRoot(): Boolean = runCatching {
        val proc = Runtime.getRuntime().exec(arrayOf("su", "-c", "id -u"))
        val out = proc.inputStream.bufferedReader().readText().trim()
        proc.waitFor() == 0 && out == "0"
    }.getOrDefault(false)

    fun applyGovernor(mode: String): String {
        val gov = when (mode.lowercase()) {
            "powersave" -> "powersave"
            "performance" -> "performance"
            else -> "schedutil"
        }
        val cmd = """
            applied=0
            for d in /sys/devices/system/cpu/cpufreq/policy*; do
              [ -d "${'$'}d" ] || continue
              avail=$(cat "${'$'}d/scaling_available_governors" 2>/dev/null)
              target="$gov"
              case "$gov" in
                performance) echo "$avail" | grep -q "performance" && target="performance" || target="schedutil" ;;
                powersave) echo "$avail" | grep -q "powersave" && target="powersave" || target="schedutil" ;;
                *) echo "$avail" | grep -q "schedutil" && target="schedutil" || target="interactive" ;;
              esac
              if [ -w "${'$'}d/scaling_governor" ]; then
                echo "$target" > "${'$'}d/scaling_governor" 2>/dev/null && applied=$((applied+1))
              fi
            done
            echo "Applied $target on $applied policy cluster(s)"
        """.trimIndent()
        return runCatching {
            val proc = Runtime.getRuntime().exec(arrayOf("su", "-c", cmd))
            val out = proc.inputStream.bufferedReader().readText().trim()
            proc.waitFor()
            out.ifEmpty { "Profile $mode ($gov) sent" }
        }.getOrElse { "Failed to apply $mode" }
    }

    fun readSnapshot(context: Context, currentMode: String): TelemetrySnapshot {
        val hasRoot = checkRoot()
        val p0 = readFirstValid(listOf("/sys/devices/system/cpu/cpufreq/policy0/scaling_cur_freq"))
            ?: if (hasRoot) readRootFile("/sys/devices/system/cpu/cpufreq/policy0/scaling_cur_freq") else null

        val bigCandidates = listOf(
            "/sys/devices/system/cpu/cpufreq/policy6/scaling_cur_freq",
            "/sys/devices/system/cpu/cpufreq/policy4/scaling_cur_freq",
            "/sys/devices/system/cpu/cpufreq/policy7/scaling_cur_freq",
            "/sys/devices/system/cpu/cpufreq/policy2/scaling_cur_freq"
        )
        val pBig = readFirstValid(bigCandidates)
            ?: if (hasRoot) bigCandidates.firstNotNullOfOrNull { readRootFile(it) } else null

        val battCap = readFirstValid(listOf(
            "/sys/class/power_supply/battery/capacity",
            "/sys/class/power_supply/bms/capacity"
        )) ?: if (hasRoot) readRootFile("/sys/class/power_supply/battery/capacity") else null

        val battTempRaw = readFirstValid(listOf(
            "/sys/class/power_supply/battery/temp",
            "/sys/class/power_supply/bms/temp"
        )) ?: if (hasRoot) readRootFile("/sys/class/power_supply/battery/temp") else null

        val thermalRaw = battTempRaw ?: run {
            val zones = File("/sys/class/thermal").listFiles()?.filter { it.name.startsWith("thermal_zone") } ?: emptyList()
            zones.mapNotNull { z ->
                runCatching {
                    val t = File(z, "temp").readText().trim().toIntOrNull()
                    if (t != null && t > 0) if (t > 1000) t / 100 else t else null
                }.getOrNull()
            }.maxOrNull()?.toString()
        }

        val currRaw = readFirstValid(listOf(
            "/sys/class/power_supply/battery/current_now",
            "/sys/class/power_supply/bms/current_now"
        )) ?: if (hasRoot) readRootFile("/sys/class/power_supply/battery/current_now") else null

        val fpsVal = readFirstValid(listOf(
            "/sys/class/graphics/fb0/measured_fps",
            "/sys/class/drm/card0-DSI-1/fps",
            "/sys/devices/virtual/graphics/fb0/fps"
        )) ?: runCatching {
            val dm = context.getSystemService(Context.DISPLAY_SERVICE) as android.hardware.display.DisplayManager
            val hz = dm.getDisplay(android.view.Display.DEFAULT_DISPLAY)?.refreshRate
            if (hz != null && hz > 0f) "${hz.toInt()}Hz" else null
        }.getOrNull()

        val littleMhz = p0?.toLongOrNull()?.div(1000)?.toString() ?: "--"
        val bigMhz = pBig?.toLongOrNull()?.div(1000)?.toString() ?: "--"
        val tempC = thermalRaw?.toDoubleOrNull()?.let { v ->
            val c = if (v > 200) v / 10.0 else v
            String.format("%.1f", c)
        } ?: "--"
        val currMa = currRaw?.toLongOrNull()?.let { kotlin.math.abs(it / 1000) }?.toString() ?: "--"
        val battText = battCap?.let { "$it%" } ?: "--"

        val log = buildString {
            appendLine("p0_khz : ${p0 ?: "N/A"}")
            appendLine("pBig   : ${pBig ?: "N/A"}")
            appendLine("temp   : ${thermalRaw ?: "N/A"}")
            appendLine("cap    : ${battCap ?: "N/A"}")
            appendLine("curr   : ${currRaw ?: "N/A"}")
            append("fps    : ${fpsVal ?: "N/A"}")
        }

        return TelemetrySnapshot(
            rootGranted = hasRoot,
            littleMhz = littleMhz,
            bigMhz = bigMhz,
            maxTempC = tempC,
            batteryPct = battText,
            currentMa = currMa,
            fpsText = fpsVal ?: "--",
            activeGovernor = currentMode,
            rawLog = log
        )
    }
}
