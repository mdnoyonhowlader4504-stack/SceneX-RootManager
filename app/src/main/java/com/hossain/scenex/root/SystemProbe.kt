package com.hossain.scenex.root

import android.content.Context
import android.hardware.display.DisplayManager
import android.view.Display
import java.io.File
import kotlin.math.abs

data class TelemetrySnapshot(
    val rootGranted: Boolean = false,
    val littleMhz: String = "--",
    val bigMhz: String = "--",
    val maxTempC: String = "--",
    val batteryPct: String = "--",
    val currentMa: String = "--",
    val fpsText: String = "--",
    val activeGovernor: String = "Basic",
    val foregroundPkg: String = "Home / System",
    val rawLog: String = "Initializing..."
)

object SystemProbe {
    private var lastAppliedMode: String? = null

    private fun readNode(path: String): String? {
        return try {
            val f = File(path)
            if (f.exists() && f.canRead()) {
                val txt = f.readText().trim()
                if (txt.isNotEmpty() && txt != "0") txt else null
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun readAsRoot(path: String): String? {
        return try {
            val p = Runtime.getRuntime().exec(arrayOf("su", "-c", "cat " + path))
            val out = p.inputStream.bufferedReader().readText().trim()
            p.waitFor()
            if (out.isNotEmpty() && out != "0") out else null
        } catch (_: Exception) {
            null
        }
    }

    fun checkRoot(): Boolean {
        return try {
            val p = Runtime.getRuntime().exec(arrayOf("su", "-c", "id -u"))
            val out = p.inputStream.bufferedReader().readText().trim()
            val code = p.waitFor()
            code == 0 && out == "0"
        } catch (_: Exception) {
            false
        }
    }

    fun getForegroundPackage(context: Context): String {
        val fromRoot = try {
            val cmd = "dumpsys activity activities 2>/dev/null | grep -E 'topResumedActivity|mResumedActivity' | head -n 1"
            val p = Runtime.getRuntime().exec(arrayOf("su", "-c", cmd))
            val line = p.inputStream.bufferedReader().readText().trim()
            p.waitFor()
            val match = Regex("([a-zA-Z0-9_]+(?:\\.[a-zA-Z0-9_]+)+)/").find(line)
            match?.groupValues?.get(1)
        } catch (_: Exception) {
            null
        }
        if (!fromRoot.isNullOrBlank()) return fromRoot

        return try {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? android.app.usage.UsageStatsManager
            val now = System.currentTimeMillis()
            val events = usm?.queryEvents(now - 5000L, now)
            var lastPkg: String? = null
            val ev = android.app.usage.UsageEvents.Event()
            while (events != null && events.hasNextEvent()) {
                events.getNextEvent(ev)
                if (ev.eventType == android.app.usage.UsageEvents.Event.ACTIVITY_RESUMED) {
                    lastPkg = ev.packageName
                }
            }
            lastPkg ?: context.packageName
        } catch (_: Exception) {
            context.packageName
        }
    }

    fun applyGovernor(mode: String, force: Boolean = false): String {
        if (!force && lastAppliedMode == mode) {
            return "Active $mode"
        }
        val gov = when (mode.lowercase()) {
            "powersave" -> "powersave"
            "performance" -> "performance"
            else -> "schedutil"
        }
        val script = "for p in /sys/devices/system/cpu/cpufreq/policy*; do " +
            "g=\"\$p/scaling_governor\"; " +
            "a=\"\$p/scaling_available_governors\"; " +
            "if [ -w \"\$g\" ]; then " +
            "if grep -q \"$gov\" \"\$a\" 2>/dev/null; then echo \"$gov\" > \"\$g\" 2>/dev/null; " +
            "else echo \"schedutil\" > \"\$g\" 2>/dev/null; fi; fi; done"
        return try {
            val proc = Runtime.getRuntime().exec(arrayOf("su", "-c", script))
            val exit = proc.waitFor()
            lastAppliedMode = mode
            if (exit == 0) "Applied $mode ($gov)" else "Requested $mode ($gov)"
        } catch (_: Exception) {
            "Failed to write governor"
        }
    }

    fun readSnapshot(context: Context, currentMode: String, fgPkg: String = "System"): TelemetrySnapshot {
        val rootOk = checkRoot()
        val p0 = readNode("/sys/devices/system/cpu/cpufreq/policy0/scaling_cur_freq")
            ?: if (rootOk) readAsRoot("/sys/devices/system/cpu/cpufreq/policy0/scaling_cur_freq") else null

        val bigPaths = listOf(
            "/sys/devices/system/cpu/cpufreq/policy6/scaling_cur_freq",
            "/sys/devices/system/cpu/cpufreq/policy4/scaling_cur_freq",
            "/sys/devices/system/cpu/cpufreq/policy7/scaling_cur_freq",
            "/sys/devices/system/cpu/cpufreq/policy2/scaling_cur_freq"
        )
        var pBig: String? = null
        for (bp in bigPaths) {
            val v = readNode(bp) ?: if (rootOk) readAsRoot(bp) else null
            if (v != null) {
                pBig = v
                break
            }
        }

        val capRaw = readNode("/sys/class/power_supply/battery/capacity")
            ?: if (rootOk) readAsRoot("/sys/class/power_supply/battery/capacity") else null

        val battTemp = readNode("/sys/class/power_supply/battery/temp")
            ?: if (rootOk) readAsRoot("/sys/class/power_supply/battery/temp") else null

        val tempRaw = battTemp ?: run {
            var best: Int? = null
            val dirs = File("/sys/class/thermal").listFiles()
            if (dirs != null) {
                for (d in dirs) {
                    if (d.name.startsWith("thermal_zone")) {
                        val tv = readNode(d.absolutePath + "/temp")?.toIntOrNull()
                        if (tv != null && tv > 0) {
                            val norm = if (tv > 1000) tv / 100 else tv
                            if (best == null || norm > best) best = norm
                        }
                    }
                }
            }
            best?.toString()
        }

        val currRaw = readNode("/sys/class/power_supply/battery/current_now")
            ?: if (rootOk) readAsRoot("/sys/class/power_supply/battery/current_now") else null

        val fpsVal = readNode("/sys/class/graphics/fb0/measured_fps")
            ?: readNode("/sys/class/drm/card0-DSI-1/fps")
            ?: try {
                val dm = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
                val hz = dm.getDisplay(Display.DEFAULT_DISPLAY)?.refreshRate
                if (hz != null && hz > 0f) hz.toInt().toString() + "Hz" else null
            } catch (_: Exception) {
                null
            }

        val littleMhz = p0?.toLongOrNull()?.div(1000L)?.toString() ?: "--"
        val bigMhz = pBig?.toLongOrNull()?.div(1000L)?.toString() ?: "--"
        val tempC = tempRaw?.toDoubleOrNull()?.let { rawVal ->
            val c = if (rawVal > 200.0) rawVal / 10.0 else rawVal
            String.format("%.1f", c)
        } ?: "--"
        val currMa = currRaw?.toLongOrNull()?.let { abs(it / 1000L).toString() } ?: "--"
        val battText = capRaw?.let { it + "%" } ?: "--"

        val logText = "fg  : " + fgPkg + "\n" +
            "p0  : " + (p0 ?: "N/A") + "\n" +
            "pBig: " + (pBig ?: "N/A") + "\n" +
            "temp: " + (tempRaw ?: "N/A") + "\n" +
            "cap : " + (capRaw ?: "N/A") + "\n" +
            "curr: " + (currRaw ?: "N/A") + "\n" +
            "fps : " + (fpsVal ?: "N/A")

        return TelemetrySnapshot(
            rootGranted = rootOk,
            littleMhz = littleMhz,
            bigMhz = bigMhz,
            maxTempC = tempC,
            batteryPct = battText,
            currentMa = currMa,
            fpsText = fpsVal ?: "--",
            activeGovernor = currentMode,
            foregroundPkg = fgPkg,
            rawLog = logText
        )
    }
}
