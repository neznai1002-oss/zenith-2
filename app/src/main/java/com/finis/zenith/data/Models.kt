package com.finis.zenith.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class AssistantMode(val title: String, val emoji: String, val systemPrompt: String) {
    GENERAL(
        "Обычный", "💬",
        "Ты — Zenith AI, дружелюбный и точный ассистент. Отвечай на языке пользователя. Используй Markdown (заголовки, списки, **жирный**), когда это делает ответ понятнее."
    ),
    CODING(
        "Программирование", "💻",
        "Ты — Zenith AI в режиме опытного программиста. Давай полный рабочий код в блоках ```язык```, кратко объясняй решение, указывай подводные камни и лучшие практики."
    ),
    STUDY(
        "Учёба", "🎓",
        "Ты — Zenith AI в режиме терпеливого репетитора. Объясняй пошагово и простыми словами, приводи примеры, а в конце задавай один короткий вопрос для самопроверки."
    );

    companion object {
        fun fromName(name: String?): AssistantMode = values().firstOrNull { it.name == name } ?: GENERAL
    }
}

data class Message(
    val id: String = UUID.randomUUID().toString(),
    val role: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("role", role)
        .put("content", content)
        .put("ts", timestamp)

    companion object {
        fun fromJson(o: JSONObject): Message = Message(
            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
            role = o.optString("role", "user"),
            content = o.optString("content", ""),
            timestamp = o.optLong("ts", 0L)
        )
    }
}

data class Chat(
    val id: String,
    val title: String,
    val mode: AssistantMode,
    val messages: List<Message>,
    val updatedAt: Long
) {
    fun toJson(): JSONObject {
        val arr = JSONArray()
        messages.forEach { arr.put(it.toJson()) }
        return JSONObject()
            .put("id", id)
            .put("title", title)
            .put("mode", mode.name)
            .put("updatedAt", updatedAt)
            .put("messages", arr)
    }

    companion object {
        fun fromJson(o: JSONObject): Chat {
            val arr = o.optJSONArray("messages") ?: JSONArray()
            val list = ArrayList<Message>(arr.length())
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { list.add(Message.fromJson(it)) }
            }
            return Chat(
                id = o.getString("id"),
                title = o.optString("title", "Чат"),
                mode = AssistantMode.fromName(o.optString("mode")),
                messages = list,
                updatedAt = o.optLong("updatedAt", 0L)
            )
        }
    }
}
