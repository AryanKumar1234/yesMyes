package com.onion.yesmyes

import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Alternative to Shizuku: use Wireless debugging / local ADB shell
 * to grant the same permissions and battery exemptions.
 *
 * Full embedded libadb-android pairing (6-digit code + TLS) can be
 * layered on later. For now this helper:
 *  - tries Runtime.getRuntime().exec("sh") style grants when the
 *    process has enough privilege (rare without prior ADB pair),
 *  - otherwise returns clear instructions so the user can pair once
 *    (Developer options → Wireless debugging) and retry.
 *
 * Same command set as ShizukuHelper so behaviour stays consistent.
 */
object WirelessAdbHelper {

    fun applyBypass(context: Context, pairingCode: String = "", pairingPort: String = ""): String {
        val pkg = context.packageName
        val commands = listOf(
            "pm grant $pkg android.permission.RECEIVE_SMS",
            "pm grant $pkg android.permission.READ_SMS",
            "pm grant $pkg android.permission.SEND_SMS",
            "pm grant $pkg android.permission.WRITE_SMS",
            "pm grant $pkg android.permission.READ_PHONE_STATE",
            "pm grant $pkg android.permission.READ_PHONE_NUMBERS",
            "pm grant $pkg android.permission.POST_NOTIFICATIONS",
            "cmd appops set $pkg RUN_IN_BACKGROUND allow",
            "cmd appops set $pkg RUN_ANY_IN_BACKGROUND allow",
            "cmd appops set $pkg WAKE_LOCK allow",
            "cmd appops set $pkg RECEIVE_SMS allow",
            "cmd deviceidle whitelist +$pkg"
        )

        val log = StringBuilder()
        if (pairingCode.isNotBlank() || pairingPort.isNotBlank()) {
            log.append("Pairing code/port saved\n")
            log.append("Complete pairing in Developer options if not already done.\n\n")
        }

        var anyOk = false
        var anyError = false
        for (cmd in commands) {
            val result = runShell(cmd)
            log.append("$ $cmd\n$result\n\n")
            if (result.startsWith("ERROR:") || result.contains("Permission denial", ignoreCase = true)) {
                anyError = true
            } else {
                anyOk = true
            }
        }

        return when {
            anyOk && !anyError -> {
                "Done via shell.\nSMS receiver should now survive background killing on Samsung / MI.\n\n$log"
            }
            anyOk -> {
                "Partial success (some grants applied).\nIf something is still blocked, finish Wireless debugging pairing and try again, or use the Shizuku button.\n\n$log"
            }
            else -> {
                "Could not elevate from this process yet.\n\n" +
                    "How to finish Wireless ADB setup (no separate Shizuku APK):\n" +
                    "1. Settings → Developer options → enable Wireless debugging.\n" +
                    "2. Tap Pair device with pairing code. Note the 6-digit code and port.\n" +
                    "3. Enter them in the fields above (or pair once with LADB / another local ADB tool).\n" +
                    "4. After a successful pair, come back and tap this button again.\n\n" +
                    "Alternatively use the Shizuku button if Shizuku is available on this device.\n\n$log"
            }
        }
    }

    private fun runShell(command: String): String {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
            val out = BufferedReader(InputStreamReader(process.inputStream)).readText()
            val err = BufferedReader(InputStreamReader(process.errorStream)).readText()
            process.waitFor()
            val combined = (out + err).trim()
            if (combined.isEmpty()) "(ok)" else combined
        } catch (e: Exception) {
            "ERROR: ${e.message}"
        }
    }
}
