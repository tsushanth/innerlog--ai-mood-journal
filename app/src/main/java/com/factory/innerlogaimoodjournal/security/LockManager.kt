package com.factory.innerlogaimoodjournal.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest

class LockManager(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "innerlog_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun isLockEnabled(): Boolean = prefs.getBoolean(KEY_LOCK_ENABLED, false)

    fun isBiometricEnabled(): Boolean = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false)

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
    }

    fun setPin(pin: String) {
        prefs.edit()
            .putString(KEY_PIN_HASH, hash(pin))
            .putBoolean(KEY_LOCK_ENABLED, true)
            .apply()
    }

    fun clearPin() {
        prefs.edit()
            .remove(KEY_PIN_HASH)
            .putBoolean(KEY_LOCK_ENABLED, false)
            .putBoolean(KEY_BIOMETRIC_ENABLED, false)
            .apply()
    }

    fun verifyPin(pin: String): Boolean {
        val stored = prefs.getString(KEY_PIN_HASH, null) ?: return false
        return stored == hash(pin)
    }

    /**
     * In-memory [android.os.SystemClock.elapsedRealtime] when the app last went to the background;
     * null when no relock is pending. Monotonic, so changing the wall clock can't skip the relock.
     */
    @Volatile
    var lastBackgroundedAt: Long? = null

    /**
     * True in a fresh process until the first relock check runs. A process killed in the background
     * loses [lastBackgroundedAt], while the nav back stack (e.g. an open entry) is restored without
     * the Lock screen, so that first check must lock regardless of the timestamp.
     */
    @Volatile
    var isFreshProcess: Boolean = true

    private fun hash(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_LOCK_ENABLED = "lock_enabled"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
    }
}

const val RELOCK_GRACE_MILLIS = 30_000L

/**
 * True when the lock is on and either the app was in the background for longer than [graceMillis],
 * or this is the first check in a [freshProcess] (state restored after the process was killed).
 */
fun shouldRelock(
    nowMillis: Long,
    backgroundedAtMillis: Long?,
    lockEnabled: Boolean,
    freshProcess: Boolean = false,
    graceMillis: Long = RELOCK_GRACE_MILLIS
): Boolean {
    if (!lockEnabled) return false
    if (freshProcess) return true
    if (backgroundedAtMillis == null) return false
    return nowMillis - backgroundedAtMillis > graceMillis
}
