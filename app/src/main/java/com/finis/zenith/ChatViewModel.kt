package com.finis.zenith

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.finis.zenith.data.AppPrefs
import com.finis.zenith.data.AssistantMode
import com.finis.zenith.data.Chat
import com.finis.zenith.data.ChatRepository
import com.finis.zenith.data.Message
import com.finis.zenith.net.ChatApi
import com.finis.zenith.pro.ProManager
import com.finis.zenith.pro.PromoResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class ChatViewModel(app: Application) : AndroidViewModel(app) {

    val prefs = AppPrefs(app)
    val pro = ProManager(app, prefs)
    private val repo = ChatRepository(app)
    private val api = ChatApi()

    var chats by mutableStateOf<List<Chat>>(emptyList())
        private set
    var currentId by mutableStateOf<String?>(null)
        private set
    val messages = mutableStateListOf<Message>()

    var isGenerating by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
    var limitReached by mutableStateOf(false)
        private set
    var mode by mutableStateOf(prefs.mode)
        private set

    var remaining by mutableIntStateOf(pro.remainingToday())
        private set
    var isPro by mutableStateOf(pro.isPro())
        private set
    var proStatus by mutableStateOf(pro.statusText())
        private set

    private var job: Job? = null
    private var generation = 0
    private var stoppedByUser = false

    init {
        viewModelScope.launch {
            chats = withContext(Dispatchers.IO) { repo.loadAll() }
        }
    }

    fun refreshStatus() {
        remaining = pro.remainingToday()
        isPro = pro.isPro()
        proStatus = pro.statusText()
    }

    fun changeMode(newMode: AssistantMode) {
        mode = newMode
        prefs.mode = newMode
        if (messages.isNotEmpty()) persist()
    }

    fun saveSettings(baseUrl: String, model: String, apiKey: String) {
        prefs.baseUrl = baseUrl
        prefs.model = model
        prefs.apiKey = apiKey
    }

    fun activatePromo(code: String): PromoResult {
        val result = pro.activate(code)
        refreshStatus()
        if (result.success) {
            limitReached = false
            error = null
        }
        return result
    }

    fun newChat() {
        stop()
        generation++
        currentId = null
        messages.clear()
        error = null
        limitReached = false
        mode = prefs.mode
    }

    fun openChat(chat: Chat) {
        stop()
        generation++
        currentId = chat.id
        messages.clear()
        messages.addAll(chat.messages)
        mode = chat.mode
        error = null
        limitReached = false
    }

    fun deleteChat(id: String) {
        if (currentId == id) newChat()
        chats = chats.filterNot { it.id == id }
        viewModelScope.launch(Dispatchers.IO) { repo.delete(id) }
    }

    fun send(text: String): Boolean {
        val content = text.trim()
        if (content.isEmpty() || isGenerating) return false
        if (prefs.apiKey.isBlank()) {
            limitReached = false
            error = "Укажите API-ключ в разделе «Настройки»."
            return false
        }
        if (!pro.isPro() && pro.remainingToday() <= 0) {
            limitReached = true
            error = "Бесплатный лимит ${AppConfig.FREE_DAILY_LIMIT} сообщений на сегодня исчерпан. Оформите Pro для безлимитного общения."
            return false
        }
        error = null
        limitReached = false

        if (currentId == null) currentId = UUID.randomUUID().toString()
        messages.add(Message(role = "user", content = content))
        if (!pro.isPro()) pro.registerMessage()
        refreshStatus()

        val history = messages.toList().takeLast(30)
        val placeholder = Message(role = "assistant", content = "")
        messages.add(placeholder)
        persist()

        val gen = ++generation
        stoppedByUser = false
        isGenerating = true

        val baseUrl = prefs.baseUrl
        val model = prefs.model
        val key = prefs.apiKey
        val systemPrompt = mode.systemPrompt

        job = viewModelScope.launch {
            val sb = StringBuilder()
            try {
                api.stream(baseUrl, key, model, systemPrompt, history).collect { piece ->
                    sb.append(piece)
                    updateMessage(gen, placeholder.id, sb.toString())
                }
                if (sb.isEmpty()) updateMessage(gen, placeholder.id, "_Сервер вернул пустой ответ._")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (sb.isEmpty()) removeMessage(gen, placeholder.id)
                if (!stoppedByUser && gen == generation) {
                    error = "Ошибка соединения: ${e.message ?: e.javaClass.simpleName}"
                }
            } finally {
                if (gen == generation) {
                    isGenerating = false
                    persist()
                }
            }
        }
        return true
    }

    fun stop() {
        if (!isGenerating) return
        stoppedByUser = true
        api.cancel()
        job?.cancel()
        isGenerating = false
        val last = messages.lastOrNull()
        if (last != null && last.role == "assistant" && last.content.isEmpty()) {
            messages.removeAt(messages.lastIndex)
        }
        persist()
    }

    private fun updateMessage(gen: Int, id: String, text: String) {
        if (gen != generation) return
        val index = messages.indexOfLast { it.id == id }
        if (index >= 0) messages[index] = messages[index].copy(content = text)
    }

    private fun removeMessage(gen: Int, id: String) {
        if (gen != generation) return
        val index = messages.indexOfLast { it.id == id }
        if (index >= 0) messages.removeAt(index)
    }

    private fun persist() {
        val id = currentId ?: return
        val snapshot = messages.toList().filter { it.content.isNotBlank() }
        if (snapshot.isEmpty()) return
        val title = snapshot.firstOrNull { it.role == "user" }?.content
            ?.replace('\n', ' ')?.take(48) ?: "Новый чат"
        val chat = Chat(id, title, mode, snapshot, System.currentTimeMillis())
        chats = listOf(chat) + chats.filterNot { it.id == id }
        viewModelScope.launch(Dispatchers.IO) { repo.save(chat) }
    }

    override fun onCleared() {
        api.cancel()
        super.onCleared()
    }
}
