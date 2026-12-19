package ir.salehi.payam.data.prefs

import android.content.Context

enum class AppLockMode {
    OFF,
    FULL_APP,
    BANKING_ONLY;

    companion object {
        fun fromString(raw: String?): AppLockMode =
            entries.firstOrNull { it.name == raw } ?: OFF
    }
}

enum class OtpCleanupMode {
    OFF,
    HOURS_24,
    DAYS_7;

    val retentionMillis: Long?
        get() = when (this) {
            OFF -> null
            HOURS_24 -> 24L * 60L * 60L * 1000L
            DAYS_7 -> 7L * 24L * 60L * 60L * 1000L
        }

    companion object {
        fun fromString(raw: String?): OtpCleanupMode =
            entries.firstOrNull { it.name == raw } ?: OFF
    }
}

class PayamSecurityPrefs(context: Context) {
    val appContext: Context = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var appLockMode: AppLockMode
        get() = AppLockMode.fromString(prefs.getString(KEY_APP_LOCK_MODE, AppLockMode.OFF.name))
        set(value) = prefs.edit().putString(KEY_APP_LOCK_MODE, value.name).apply()

    var hideNotificationBodyOnLockScreen: Boolean
        get() = prefs.getBoolean(KEY_HIDE_NOTIFICATION_BODY, false)
        set(value) = prefs.edit().putBoolean(KEY_HIDE_NOTIFICATION_BODY, value).apply()

    var otpCleanupMode: OtpCleanupMode
        get() = OtpCleanupMode.fromString(prefs.getString(KEY_OTP_CLEANUP, OtpCleanupMode.OFF.name))
        set(value) = prefs.edit().putString(KEY_OTP_CLEANUP, value.name).apply()

    var hideExpiredDiscounts: Boolean
        get() = prefs.getBoolean(KEY_HIDE_EXPIRED_DISCOUNTS, false)
        set(value) = prefs.edit().putBoolean(KEY_HIDE_EXPIRED_DISCOUNTS, value).apply()

    companion object {
        private const val PREFS_NAME = "payamyar_security_prefs"
        private const val KEY_APP_LOCK_MODE = "app_lock_mode"
        private const val KEY_HIDE_NOTIFICATION_BODY = "hide_notification_body"
        private const val KEY_OTP_CLEANUP = "otp_cleanup_mode"
        private const val KEY_HIDE_EXPIRED_DISCOUNTS = "hide_expired_discounts"
    }
}