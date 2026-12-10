package com.example.model

import java.util.concurrent.TimeUnit
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Website-sold Pro unlock codes.
 *
 * Codes look like:  MMPRO-MBCDE-FGHJK-LMNPQ   (15 payload characters)
 *
 * Layout of the 15 payload characters:
 *  - char 0      : plan marker — 'M' = Monthly, 'Y' = Yearly, 'L' = Lifetime
 *  - chars 1..4  : serial number, base-32 (custom alphabet below)
 *  - chars 5..14 : first 50 bits of HMAC-SHA256(secret, "<PLAN>:<serial>"),
 *                  encoded 5 bits per character in the same alphabet
 *
 * The alphabet deliberately excludes 0/O/1/I so codes are easy to read off a
 * receipt or email and type on a jobsite without mix-ups.
 *
 * Validation is 100% offline: the app recomputes the HMAC from the shared
 * secret and compares. The matching generator script lives with the seller
 * (generate_codes.py) and uses the same secret — keep that secret private;
 * anyone who has it can mint valid codes.
 */
enum class UnlockPlan(
    val storageKey: String,
    val codeMarker: Char,
    val durationDays: Long?,
    val displayLabel: String
) {
    MONTHLY("MONTHLY", 'M', 30L, "Pro Monthly — Unlock Code"),
    YEARLY("YEARLY", 'Y', 365L, "Pro Yearly — Unlock Code"),
    LIFETIME("LIFETIME", 'L', null, "Pro Lifetime — Unlock Code");

    companion object {
        fun fromStorageKey(key: String?): UnlockPlan? = entries.firstOrNull { it.storageKey == key }
        fun fromMarker(marker: Char): UnlockPlan? = entries.firstOrNull { it.codeMarker == marker }
    }
}

object UnlockCodes {
    // Shared secret for website unlock codes. The seller-side generator script
    // holds the same value — never publish it outside the app binary.
    private const val SECRET = "16065b6ad329f8ca7050736050d449311dc7f545a7e61017860680beb99a41b5"

    private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private const val PAYLOAD_LENGTH = 15

    private fun hmacTopBits(plan: UnlockPlan, serial: Int): Long {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(SECRET.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        val digest = mac.doFinal("${plan.storageKey}:$serial".toByteArray(Charsets.UTF_8))
        var n = 0L
        for (i in 0 until 8) {
            n = (n shl 8) or (digest[i].toLong() and 0xFF)
        }
        return n
    }

    private fun expectedPayload(plan: UnlockPlan, serial: Int): String {
        val sb = StringBuilder(PAYLOAD_LENGTH)
        sb.append(plan.codeMarker)
        for (j in 0 until 4) {
            val shift = 5 * (3 - j)
            sb.append(ALPHABET[(serial shr shift) and 31])
        }
        val n = hmacTopBits(plan, serial)
        for (i in 0 until 10) {
            val shift = 64 - 5 * (i + 1)
            sb.append(ALPHABET[((n ushr shift) and 31L).toInt()])
        }
        return sb.toString()
    }

    /**
     * Returns the plan a code grants, or null if the code is not one of ours.
     * Accepts codes with or without the "MMPRO" prefix, dashes, spaces, and
     * in any letter case.
     */
    fun validate(rawCode: String): UnlockPlan? {
        var cleaned = rawCode.uppercase().filter { it.isLetterOrDigit() }
        if (cleaned.startsWith("MMPRO")) cleaned = cleaned.removePrefix("MMPRO")
        if (cleaned.length != PAYLOAD_LENGTH) return null
        if (cleaned.any { it !in ALPHABET }) return null
        val plan = UnlockPlan.fromMarker(cleaned[0]) ?: return null
        var serial = 0
        for (j in 1..4) {
            serial = (serial shl 5) or ALPHABET.indexOf(cleaned[j])
        }
        return if (cleaned == expectedPayload(plan, serial)) plan else null
    }

    /**
     * Whether a redeemed code's Pro window is still open.
     *
     * NOTE: expiry is judged by the phone's own clock — this app works fully
     * offline, so there is no server to check the real date against. A user
     * who rolls their device clock back can stretch a Monthly/Yearly code.
     * Accepted trade-off for a no-account, offline-first app.
     */
    fun isEntitlementActive(plan: UnlockPlan, activatedAtMillis: Long, nowMillis: Long): Boolean {
        if (activatedAtMillis <= 0L) return false
        val days = plan.durationDays ?: return true // Lifetime never expires
        val expiresAt = activatedAtMillis + TimeUnit.DAYS.toMillis(days)
        return nowMillis < expiresAt
    }
}
