package com.finis.zenith.data

import android.content.Context
import org.json.JSONObject
import java.io.File

class ChatRepository(context: Context) {

    private val dir = File(context.filesDir, "chats").apply { if (!exists()) mkdirs() }

    fun loadAll(): List<Chat> {
        val files = dir.listFiles() ?: return emptyList()
        return files
            .filter { it.isFile && it.name.endsWith(".json") }
            .mapNotNull { file ->
                try {
                    Chat.fromJson(JSONObject(file.readText()))
                } catch (e: Exception) {
                    null
                }
            }
            .sortedByDescending { it.updatedAt }
    }

    @Synchronized
    fun save(chat: Chat) {
        val json = chat.toJson().toString()
        val tmp = File(dir, "${chat.id}.tmp")
        val target = File(dir, "${chat.id}.json")
        tmp.writeText(json)
        if (!tmp.renameTo(target)) {
            target.writeText(json)
            tmp.delete()
        }
    }

    @Synchronized
    fun delete(id: String) {
        File(dir, "$id.json").delete()
    }
}
