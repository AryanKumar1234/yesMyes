package com.onion.yesmyes

import android.content.Context

/**
 * Previously used the Shizuku library. The library dependency was removed so
 * GitHub Actions can build reliably. Prefer the Wireless ADB button in Settings
 * (same permission + battery grants). If you install Shizuku separately you can
 * still use shell grants via a local ADB session.
 */
object ShizukuHelper {

    fun isShizukuRunning(): Boolean = false

    fun isPermissionGranted(): Boolean = false

    fun requestPermission() {}

    fun applyBypass(context: Context): String {
        return "Shizuku library is not bundled in this build (CI-friendly).\n\n" +
            "Use the **Become invulnerable (Wireless ADB)** button instead:\n" +
            "1. Settings → Developer options → Wireless debugging ON\n" +
            "2. Pair device with pairing code (note code + port)\n" +
            "3. Enter them in the fields and tap the Wireless ADB button\n\n" +
            "That path runs the same pm grant + appops + deviceidle whitelist commands."
    }
}
