package com.onion.yesmyes

import android.content.Context
import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Uses Shizuku (shell privileges) to force the permissions and
 * background exemptions that Samsung / other OEMs normally block.
 * One-time authorization is enough.
 */
object ShizukuHelper {

    fun isShizukuRunning(): Boolean = try {
        Shizuku.pingBinder()
    } catch (_: Exception) {
        false
    }

    fun isPermissionGranted(): Boolean = try {
        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (_: Exception) {
        false
    }

    fun requestPermission() {
        try {
            if (Shizuku.pingBinder() &&
                Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED
            ) {
                Shizuku.requestPermission(1001)
            }
        } catch (_: Exception) {
        }
    }

    /**
     * Grants SMS-related permissions and sets the important
     * appops / deviceidle flags so the SMS receiver survives
     * aggressive battery optimization (especially Samsung).
     */
    fun applyBypass(context: Context): String {
        if (!isShizukuRunning()) {
            return "Shizuku is not running.\n\n" +
                "1. Install Shizuku (https://shizuku.rikka.app)\n" +
                "2. Start it (Wireless debugging or root)\n" +
                "3. Come back and tap the button again."
        }

        if (!isPermissionGranted()) {
            requestPermission()
            return "Please grant Shizuku permission in the dialog, then tap the button again."
        }

        val pkg = context.packageName
        val commands = listOf(
            // Runtime permissions
            "pm grant $pkg android.permission.RECEIVE_SMS",
            "pm grant $pkg android.permission.READ_SMS",
            "pm grant $pkg android.permission.SEND_SMS",
            "pm grant $pkg android.permission.WRITE_SMS",
            "pm grant $pkg android.permission.READ_PHONE_STATE",
            "pm grant $pkg android.permission.READ_PHONE_NUMBERS",
            "pm grant $pkg android.permission.POST_NOTIFICATIONS",
            // Background / battery exemptions
            "cmd appops set $pkg RUN_IN_BACKGROUND allow",
            "cmd appops set $pkg RUN_ANY_IN_BACKGROUND allow",
            "cmd appops set $pkg WAKE_LOCK allow",
            "cmd appops set $pkg RECEIVE_SMS allow",
            "cmd deviceidle whitelist +$pkg"
        )

        val log = StringBuilder()
        var anyError = false
        for (cmd in commands) {
            val result = runShell(cmd)
            log.append("$ $cmd\n$result\n\n")
            if (result.startsWith("ERROR:")) anyError = true
        }

        return if (anyError) {
            "Finished with some errors (see below).\nMost grants should still have applied.\n\n$log"
        } else {
            "Done.\nSMS receiver should now survive background killing on Samsung and other OEMs.\n\n$log"
        }
    }

    private fun runShell(command: String): String {
        return try {
            val process = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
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
