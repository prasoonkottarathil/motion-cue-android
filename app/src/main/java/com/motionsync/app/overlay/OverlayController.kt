package com.motionsync.app.overlay

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

object OverlayController {
    fun hasOverlayPermission(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun permissionIntent(context: Context): Intent = Intent(
        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
        Uri.parse("package:${context.packageName}")
    )

    fun start(context: Context) {
        val intent = Intent(context, MotionOverlayService::class.java)
            .putExtra(EXTRA_START_VISIBLE, true)
        ContextCompat.startForegroundService(context, intent)
    }

    fun stop(context: Context) {
        context.stopService(Intent(context, MotionOverlayService::class.java))
    }

    fun notificationPermissionNeeded(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    const val EXTRA_START_VISIBLE = "com.motionsync.app.overlay.START_VISIBLE"
}
