package com.hossain.scenex.root

import java.io.BufferedReader
import java.io.InputStreamReader

object RootShell {
    fun isRootAvailable(): Boolean {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", "id"))
            val output = BufferedReader(InputStreamReader(process.inputStream)).readLine() ?: ""
            process.waitFor() == 0 && output.contains("uid=0")
        } catch (_: Exception) {
            false
        }
    }

    fun exec(command: String): String {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", command))
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val errReader = BufferedReader(InputStreamReader(process.errorStream))
            val out = reader.readText().trim()
            val err = errReader.readText().trim()
            process.waitFor()
            if (out.isNotEmpty()) out else err
        } catch (e: Exception) {
            "ERR: ${e.message}"
        }
    }

    fun readFile(path: String): String {
        return exec("if [ -e '$path' ]; then cat '$path' 2>/dev/null; else echo 'MISSING'; fi")
    }

    fun writeFile(path: String, value: String): Boolean {
        val result = exec("if [ -w '$path' ]; then echo '$value' > '$path' && echo 'OK'; else echo 'NO_WRITE'; fi")
        return result.contains("OK")
    }
}
