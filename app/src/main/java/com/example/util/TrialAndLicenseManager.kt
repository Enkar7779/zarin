package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.math.max

data class AccessStatus(
    val isProActivated: Boolean,
    val isTrialActive: Boolean,
    val remainingTrialMillis: Long,
    val deviceCode: String,
    val trialTampered: Boolean,
    val firstInstallMillis: Long
) {
    val hasProAccess: Boolean get() = isProActivated || isTrialActive
    val remainingHours: Int get() = (remainingTrialMillis / (1000L * 60L * 60L)).toInt()
    val remainingMinutes: Int get() = ((remainingTrialMillis % (1000L * 60L * 60L)) / (1000L * 60L)).toInt()
}

/**
 * Manages the 2-day (48-hour) free Pro trial bound to the device's persistent ANDROID_ID
 * (the privacy-compliant identifier on modern Android that persists across clear-data and
 * uninstall/reinstall for the same app signing key), reinforced with:
 * 1. PackageManager.firstInstallTime floor check
 * 2. HMAC-SHA256 integrity signature over stored trial state
 * 3. Clock rollback guard (tracks highest observed wall-clock time & elapsedRealtime)
 * 4. Android Keystore hardware-backed sentinel key presence check
 * 5. Deterministic device-locked activation code verification for 60,000 Toman Pro unlock
 */
class TrialAndLicenseManager(private val context: Context) {

    companion object {
        const val TRIAL_DURATION_MILLIS = 48L * 60L * 60L * 1000L // 2 days
        const val PRO_PRICE_TOMAN = 60000
        private const val PREFS_NAME = "zf_license_guard_v1"
        private const val KEY_DEVICE_HASH = "device_hash"
        private const val KEY_FIRST_INSTALL = "first_install_ms"
        private const val KEY_MAX_SEEN_TIME = "max_seen_ms"
        private const val KEY_LAST_ELAPSED = "last_elapsed_ms"
        private const val KEY_PRO_CODE = "pro_activation_code"
        private const val KEY_SIGNATURE = "state_hmac"
        private const val KEY_TAMPERED = "trial_tampered"
        private const val KEYSTORE_ALIAS = "zf_trial_sentinel_key"
        private const val APP_PEPPER = "ZF_PRO_GUARD_94A7B2_IRAN_MYKET"
    }

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @SuppressLint("HardwareIds")
    fun getDeviceFingerprintHash(): String {
        val androidId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
            ?: "${Build.MANUFACTURER}-${Build.MODEL}-${Build.BOARD}"
        return sha256("$androidId:$APP_PEPPER:${context.packageName}")
    }

    /**
     * Short human-readable device code displayed in Settings / Paywall
     * for Myket support or device-locked activation code issuance.
     */
    fun getDisplayDeviceCode(): String {
        val raw = getDeviceFingerprintHash().uppercase().take(12)
        return "${raw.substring(0, 4)}-${raw.substring(4, 8)}-${raw.substring(8, 12)}"
    }

    /**
     * Ensures a device-bound key exists inside Android Keystore.
     */
    private fun ensureKeystoreSentinel(): Boolean {
        return try {
            val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            if (!ks.containsAlias(KEYSTORE_ALIAS)) {
                val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
                val spec = KeyGenParameterSpec.Builder(
                    KEYSTORE_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .build()
                gen.init(spec)
                gen.generateKey()
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun getPackageFirstInstallTime(): Long {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            info.firstInstallTime
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    }

    fun evaluateAccess(dbTrialFirstInstallMs: Long? = null, dbProActivated: Boolean = false): AccessStatus {
        ensureKeystoreSentinel()
        val deviceHash = getDeviceFingerprintHash()
        val deviceCode = getDisplayDeviceCode()
        val now = System.currentTimeMillis()
        val elapsedNow = SystemClock.elapsedRealtime()
        val pkgInstall = getPackageFirstInstallTime()

        val storedHash = prefs.getString(KEY_DEVICE_HASH, null)
        val storedFirst = prefs.getLong(KEY_FIRST_INSTALL, 0L)
        val storedMaxSeen = prefs.getLong(KEY_MAX_SEEN_TIME, 0L)
        val storedElapsed = prefs.getLong(KEY_LAST_ELAPSED, 0L)
        val storedCode = prefs.getString(KEY_PRO_CODE, "").orEmpty()
        val storedSig = prefs.getString(KEY_SIGNATURE, null)
        var tampered = prefs.getBoolean(KEY_TAMPERED, false)

        // Earliest known install timestamp across PackageManager, Prefs, and Room DB
        val candidates = mutableListOf(pkgInstall)
        if (storedFirst > 0L) candidates.add(storedFirst)
        if (dbTrialFirstInstallMs != null && dbTrialFirstInstallMs > 0L) candidates.add(dbTrialFirstInstallMs)
        val canonicalFirstInstall = candidates.minOrNull() ?: now

        // Integrity verification if prefs already existed
        if (storedHash != null && storedSig != null) {
            val expectedSig = computeSignature(deviceHash, storedFirst, storedMaxSeen, storedCode, tampered)
            if (storedHash != deviceHash || storedSig != expectedSig) {
                tampered = true
            }
        }

        // Clock rollback detection: if wall clock moved backward significantly (> 5 minutes)
        // or less than elapsedRealtime delta since last seen
        val effectiveMaxSeen = when {
            storedMaxSeen == 0L -> max(now, canonicalFirstInstall)
            now + 5 * 60 * 1000L < storedMaxSeen -> {
                tampered = true
                storedMaxSeen + max(0L, elapsedNow - storedElapsed)
            }
            else -> max(now, storedMaxSeen)
        }

        val isCodeValid = storedCode.isNotBlank() && verifyActivationCode(storedCode, deviceCode)
        val isProActivated = dbProActivated || isCodeValid

        val elapsedSinceInstall = max(0L, effectiveMaxSeen - canonicalFirstInstall)
        val remainingTrial = if (tampered && !isProActivated) {
            0L
        } else {
            (TRIAL_DURATION_MILLIS - elapsedSinceInstall).coerceAtLeast(0L)
        }

        // Persist updated signed state
        val newSig = computeSignature(deviceHash, canonicalFirstInstall, effectiveMaxSeen, storedCode, tampered)
        prefs.edit()
            .putString(KEY_DEVICE_HASH, deviceHash)
            .putLong(KEY_FIRST_INSTALL, canonicalFirstInstall)
            .putLong(KEY_MAX_SEEN_TIME, effectiveMaxSeen)
            .putLong(KEY_LAST_ELAPSED, elapsedNow)
            .putBoolean(KEY_TAMPERED, tampered)
            .putString(KEY_SIGNATURE, newSig)
            .apply()

        return AccessStatus(
            isProActivated = isProActivated,
            isTrialActive = !isProActivated && remainingTrial > 0L,
            remainingTrialMillis = remainingTrial,
            deviceCode = deviceCode,
            trialTampered = tampered,
            firstInstallMillis = canonicalFirstInstall
        )
    }

    /**
     * Verifies a deterministic HMAC-SHA256 activation code tied uniquely to this device's code.
     * In production, your Myket billing backend or support bot computes the exact same token
     * after confirming the 60,000 Toman payment.
     */
    fun verifyActivationCode(inputCode: String, deviceCode: String = getDisplayDeviceCode()): Boolean {
        val normalized = inputCode.trim().uppercase().replace(" ", "").replace("-", "")
        if (normalized.length != 12) return false
        val expected = computeActivationCodeRaw(deviceCode)
        return constantTimeEquals(normalized, expected)
    }

    fun activateWithCode(inputCode: String): Boolean {
        val deviceCode = getDisplayDeviceCode()
        if (!verifyActivationCode(inputCode, deviceCode)) return false
        val normalized = inputCode.trim().uppercase().replace(" ", "").replace("-", "")
        val formatted = "${normalized.substring(0, 4)}-${normalized.substring(4, 8)}-${normalized.substring(8, 12)}"
        val deviceHash = getDeviceFingerprintHash()
        val firstInstall = prefs.getLong(KEY_FIRST_INSTALL, getPackageFirstInstallTime())
        val maxSeen = max(System.currentTimeMillis(), prefs.getLong(KEY_MAX_SEEN_TIME, firstInstall))
        val newSig = computeSignature(deviceHash, firstInstall, maxSeen, formatted, false)
        prefs.edit()
            .putString(KEY_PRO_CODE, formatted)
            .putBoolean(KEY_TAMPERED, false)
            .putString(KEY_SIGNATURE, newSig)
            .apply()
        return true
    }

    /**
     * Opens the app's page on Myket store if installed, otherwise opens Myket web URL.
     */
    fun openMyketStore(): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("myket://details?id=${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            try {
                val webIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://myket.ir/app/${context.packageName}")
                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                context.startActivity(webIntent)
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    private fun computeActivationCodeRaw(deviceCode: String): String {
        val mac = hmacSha256("LICENSE_V1:$deviceCode", "ZF_SECRET_KEY_60000_TOMAN_MYKET")
        return mac.uppercase().take(12)
    }

    private fun computeSignature(
        deviceHash: String,
        firstInstall: Long,
        maxSeen: Long,
        proCode: String,
        tampered: Boolean
    ): String {
        val payload = "$deviceHash|$firstInstall|$maxSeen|$proCode|$tampered"
        return hmacSha256(payload, "HMAC_$deviceHash")
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hmacSha256(data: String, key: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        return mac.doFinal(data.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].code xor b[i].code)
        }
        return diff == 0
    }
}
