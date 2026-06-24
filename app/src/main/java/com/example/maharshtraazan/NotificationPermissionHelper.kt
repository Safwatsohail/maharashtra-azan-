package com.example.maharshtraazan

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.appcompat.app.AlertDialog

/**
 * Helper class to handle notification permissions for Android 13+ (API 33+)
 * and provide user-friendly permission request dialogs
 */
class NotificationPermissionHelper(private val activity: Activity) {

    companion object {
        const val NOTIFICATION_PERMISSION_REQUEST_CODE = 1001
        private const val NOTIFICATION_PERMISSION = Manifest.permission.POST_NOTIFICATIONS
    }

    /**
     * Check if notification permission is granted
     */
    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                activity,
                NOTIFICATION_PERMISSION
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            // For Android 12 and below, notifications are enabled by default
            true
        }
    }

    /**
     * Request notification permission with user-friendly explanation
     */
    fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (shouldShowRationale()) {
                showPermissionRationaleDialog()
            } else {
                requestPermissionDirectly()
            }
        }
    }

    /**
     * Check if we should show rationale for notification permission
     */
    private fun shouldShowRationale(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                NOTIFICATION_PERMISSION
            )
        } else {
            false
        }
    }

    /**
     * Show explanation dialog before requesting permission
     */
    private fun showPermissionRationaleDialog() {
        AlertDialog.Builder(activity)
            .setTitle("Enable Prayer Notifications")
            .setMessage("This app needs notification permission to:\n\n" +
                    "• Remind you 5 minutes before each prayer time\n" +
                    "• Alert you when it's time for Azan\n" +
                    "• Notify you 5 minutes before Iqamah\n\n" +
                    "Never miss a prayer again!")
            .setIcon(R.drawable.logo)
            .setPositiveButton("Allow Notifications") { _, _ ->
                requestPermissionDirectly()
            }
            .setNegativeButton("Not Now") { dialog, _ ->
                dialog.dismiss()
                showPermissionDeniedInfo()
            }
            .setCancelable(false)
            .show()
    }

    /**
     * Request permission directly from system
     */
    private fun requestPermissionDirectly() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                activity,
                arrayOf(NOTIFICATION_PERMISSION),
                NOTIFICATION_PERMISSION_REQUEST_CODE
            )
        }
    }

    /**
     * Show info when permission is denied
     */
    private fun showPermissionDeniedInfo() {
        AlertDialog.Builder(activity)
            .setTitle("Notifications Disabled")
            .setMessage("You can enable prayer notifications anytime in:\n\n" +
                    "Settings → Apps → Maharashtra Azan → Notifications")
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    /**
     * Handle permission result
     */
    fun handlePermissionResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
        onGranted: () -> Unit = {},
        onDenied: () -> Unit = {}
    ) {
        if (requestCode == NOTIFICATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showPermissionGrantedDialog()
                onGranted()
            } else {
                showPermissionDeniedInfo()
                onDenied()
            }
        }
    }

    /**
     * Show success dialog when permission is granted
     */
    private fun showPermissionGrantedDialog() {
        AlertDialog.Builder(activity)
            .setTitle("Notifications Enabled! 🕌")
            .setMessage("Perfect! You'll now receive:\n\n" +
                    "✅ Prayer time reminders\n" +
                    "✅ Azan notifications\n" +
                    "✅ Iqamah alerts\n\n" +
                    "Never miss a prayer again!")
            .setPositiveButton("Great!") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    /**
     * Show initial welcome dialog explaining notifications
     */
    fun showWelcomeNotificationDialog() {
        if (!hasNotificationPermission()) {
            AlertDialog.Builder(activity)
                .setTitle("Welcome to Maharashtra Azan! 🕌")
                .setMessage("Stay connected with your prayers!\n\n" +
                        "This app can send you gentle reminders for:\n" +
                        "• Prayer times (Azan)\n" +
                        "• Iqamah times\n" +
                        "• Pre-prayer reminders\n\n" +
                        "Would you like to enable notifications?")
                .setIcon(R.drawable.logo)
                .setPositiveButton("Yes, Enable") { _, _ ->
                    requestNotificationPermission()
                }
                .setNegativeButton("Maybe Later") { dialog, _ ->
                    dialog.dismiss()
                }
                .setCancelable(true)
                .show()
        }
    }
}
