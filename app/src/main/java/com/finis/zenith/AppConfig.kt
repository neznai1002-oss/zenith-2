package com.finis.zenith

import android.net.Uri

data class Product(
    val name: String,
    val emoji: String,
    val tagline: String,
    val description: String,
    val tags: List<String>,
    val url: String
)

object AppConfig {
    const val TELEGRAM_USERNAME = "Maksim29112"
    const val TELEGRAM_URL = "https://t.me/Maksim29112"

    const val PRICE_MONTH = "299 ₽ / мес"
    const val PRICE_FOREVER = "1990 ₽ / навсегда"

    const val DEFAULT_BASE_URL = "https://api.example.com/v1"
    const val DEFAULT_MODEL = "deepseek-v3"

    const val PROMO_SECRET = "ZN2026_PROMO_K7Q4X9"
    const val FREE_DAILY_LIMIT = 15
    const val LIFETIME_DATE = "20991231"

    const val GITHUB_USER = "neznai1002-oss"
    const val REPO_URL = "https://github.com/$GITHUB_USER/zenith-2"
    const val RELEASES_URL = "$REPO_URL/releases/latest"
    const val UPDATE_URL = "https://raw.githubusercontent.com/$GITHUB_USER/zenith-2/main/landing/update.json"

    fun telegramWithText(text: String): String = "$TELEGRAM_URL?text=" + Uri.encode(text)

    fun proRequestUrl(userId: String): String =
        telegramWithText("Здравствуйте! Хочу оформить Zenith Pro. Мой ID: $userId")

    val PRODUCTS: List<Product> by lazy {
        listOf(
            Product(
                name = "Zenith AI",
                emoji = "✦",
                tagline = "ИИ-ассистент для Android",
                description = "Потоковые ответы, Markdown, режимы «Программирование» и «Учёба», локальная история чатов и подписка Pro.",
                tags = listOf("Android", "AI", "Compose"),
                url = RELEASES_URL
            ),
            Product(
                name = "HostFinis",
                emoji = "☁",
                tagline = "Хостинг для ваших проектов",
                description = "Размещение сайтов, ботов и сервисов с поддержкой от команды Finis. Напишите нам, чтобы подобрать тариф.",
                tags = listOf("Хостинг", "VPS", "Боты"),
                url = telegramWithText("Здравствуйте! Интересует HostFinis.")
            ),
            Product(
                name = "FinisHub",
                emoji = "◆",
                tagline = "Хаб проектов Finis",
                description = "Единое место для новостей, обновлений и инструментов экосистемы Finis.",
                tags = listOf("Экосистема", "Новости"),
                url = telegramWithText("Здравствуйте! Хочу узнать про FinisHub.")
            )
        )
    }
}
