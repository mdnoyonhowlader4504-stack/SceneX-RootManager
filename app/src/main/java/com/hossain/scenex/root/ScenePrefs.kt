package com.hossain.scenex.root

import android.content.Context
import android.content.SharedPreferences

class ScenePrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("scenex_scene_prefs", Context.MODE_PRIVATE)

    fun getGlobalMode(): String = prefs.getString("global_mode", "Basic") ?: "Basic"

    fun setGlobalMode(mode: String) {
        prefs.edit().putString("global_mode", mode).apply()
    }

    fun isNotifEnabled(): Boolean = prefs.getBoolean("notif_enabled", false)

    fun setNotifEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("notif_enabled", enabled).apply()
    }

    fun getAppMode(pkg: String): String? = prefs.getString("app_mode_$pkg", null)

    fun setAppMode(pkg: String, mode: String?) {
        val ed = prefs.edit()
        if (mode == null) ed.remove("app_mode_$pkg")
        else ed.putString("app_mode_$pkg", mode)
        ed.apply()
    }

    fun getAllOverrides(): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        for (entry in prefs.all.entries) {
            val k = entry.key
            val v = entry.value as? String
            if (k.startsWith("app_mode_") && v != null) {
                out[k.removePrefix("app_mode_")] = v
            }
        }
        return out
    }
}
