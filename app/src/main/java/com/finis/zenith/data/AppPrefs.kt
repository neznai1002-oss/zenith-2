package com.finis.zenith.data

import android.content.Context
import com.finis.zenith.AppConfig

class AppPrefs(context: Context) {

    private val sp = context.getSharedPreferences("zenith_prefs", Context.MODE_PRIVATE)

    var baseUrl: String
        get() = sp.getString(KEY_BASE_URL, null)?.takeIf { it.isNotBlank() } ?: AppConfig.DEFAULT_BASE_URL
        set(value) { sp.edit().putString(KEY_BASE_URL, value.trim()).apply() }

    var model: String
        get() = sp.getString(KEY_MODEL, null)?.takeIf { it.isNotBlank() } ?: AppConfig.DEFAULT_MODEL
        set(value) { sp.edit().putString(KEY_MODEL, value.trim()).apply() }

    var apiKey: String
        get() = sp.getString(KEY_API_KEY, "") ?: ""
        set(value) { sp.edit().putString(KEY_API_KEY, value.trim()).apply() }

    var mode: AssistantMode
        get() = AssistantMode.fromName(sp.getString(KEY_MODE, null))
        set(value) { sp.edit().putString(KEY_MODE, value.name).apply() }

    var proUntil: String
        get() = sp.getString(KEY_PRO_UNTIL, "") ?: ""
        set(value) { sp.edit().putString(KEY_PRO_UNTIL, value).apply() }

    var counterDate: String
        get() = sp.getString(KEY_COUNTER_DATE, "") ?: ""
        set(value) { sp.edit().putString(KEY_COUNTER_DATE, value).apply() }

    var counterValue: Int
        get() = sp.getInt(KEY_COUNTER_VALUE, 0)
        set(value) { sp.edit().putInt(KEY_COUNTER_VALUE, value).apply() }

    companion object {
        private const val KEY_BASE_URL = "base_url"
        private const val KEY_MODEL = "model"
        private const val KEY_API_KEY = "api_key"
        private const val KEY_MODE = "mode"
        private const val KEY_PRO_UNTIL = "pro_until"
        private const val KEY_COUNTER_DATE = "counter_date"
        private const val KEY_COUNTER_VALUE = "counter_value"
    }
}
