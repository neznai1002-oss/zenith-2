package com.finis.zenith.pro

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import com.finis.zenith.AppConfig
import com.finis.zenith.data.AppPrefs
import java.security.MessageDigest
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

data class PromoResult(val success: Boolean, val message: String)

class ProManager(private val context: Context, private val prefs: AppPrefs) {

    val userId: String by lazy { buildUserId() }

    @SuppressLint("HardwareIds")
    private fun buildUserId(): String {
        val androidId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
            ?.takeIf { it.isNotBlank() } ?: "zenith-fallback"
        return "ZN-" + sha256Hex("zenith-id:$androidId").substring(0, 6).uppercase()
    }

    fun today(): String = LocalDate.now().format(FORMAT)

    fun isPro(): Boolean {
        val until = prefs.proUntil
        return until.length == 8 && until >= today()
    }

    fun remainingToday(): Int {
        if (prefs.counterDate != today()) return AppConfig.FREE_DAILY_LIMIT
        return (AppConfig.FREE_DAILY_LIMIT - prefs.counterValue).coerceAtLeast(0)
    }

    fun registerMessage() {
        val t = today()
        if (prefs.counterDate != t) {
            prefs.counterDate = t
            prefs.counterValue = 0
        }
        prefs.counterValue = prefs.counterValue + 1
    }

    fun statusText(): String {
        val until = prefs.proUntil
        return when {
            !isPro() && until.length == 8 -> "Pro истёк ${human(until)} • бесплатный тариф"
            !isPro() -> "Бесплатный тариф"
            until == AppConfig.LIFETIME_DATE -> "Pro навсегда ✦"
            else -> "Pro активен до ${human(until)}"
        }
    }

    private fun human(d: String): String = "${d.substring(6, 8)}.${d.substring(4, 6)}.${d.substring(0, 4)}"

    private fun expectedHash(date: String): String =
        sha256Hex("$userId|$date\vert{}${AppConfig.PROMO_SECRET}").substring(0, 10).uppercase()

    fun activate(raw: String): PromoResult {
        val code = raw.trim().uppercase().replace(" ", "")
        val match = PROMO_REGEX.matchEntire(code)
            ?: return PromoResult(false, "Неверный формат. Пример: ZNPRO-20270109-1A2B3C4D5E")
        val date = match.groupValues[1]
        val hash = match.groupValues[2]
        try {
            LocalDate.parse(date, FORMAT)
        } catch (e: DateTimeParseException) {
            return PromoResult(false, "Некорректная дата в промокоде")
        }
        if (expectedHash(date) != hash) return PromoResult(false, "Промокод не подходит к вашему ID $userId")
        if (date < today()) return PromoResult(false, "Срок действия промокода истёк")
        val current = prefs.proUntil
        if (current.length == 8 && current >= date) {
            return PromoResult(true, "Подписка уже активна: ${statusText()}")
        }
        prefs.proUntil = date
        return PromoResult(true, "Готово! ${statusText()}")
    }

    companion object {
        val FORMAT: DateTimeFormatter = DateTimeFormatter.BASIC_ISO_DATE
        private val PROMO_REGEX = Regex("""^ZNPRO-(\d{8})-([0-9A-F]{10})$""")

        fun sha256Hex(input: String): String =
            MessageDigest.getInstance("SHA-256")
                .digest(input.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
    }
}
