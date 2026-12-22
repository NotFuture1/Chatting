package org.polyfrost.chatting.chat

import cc.polyfrost.oneconfig.libs.caffeine.cache.Cache
import cc.polyfrost.oneconfig.libs.caffeine.cache.Caffeine
import org.polyfrost.chatting.hook.ChatLineHook
import net.minecraft.client.gui.ChatLine
import net.minecraft.util.ChatComponentText
import org.polyfrost.chatting.chat.ChatTabs.currentTabs
import org.polyfrost.chatting.hook.ChatHook
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

object ChatSearchingManager {
    private var counter: AtomicInteger = AtomicInteger(0)
    private var POOL: ThreadPoolExecutor = ThreadPoolExecutor(
        50, 50,
        0L, TimeUnit.SECONDS,
        LinkedBlockingQueue()
    ) { r ->
        Thread(
            r,
            "Chat Filter Cache Thread ${counter.incrementAndGet()}"
        )
    }

    @JvmStatic
    val cache: Cache<String, List<ChatLine>> = Caffeine.newBuilder().executor(POOL).maximumSize(5000).build()

    private var cachedRows: List<ChatLine>? = null
    private var cachedSize = -1
    private var query = ChatQuery("")
    var lastSearch = ""
        set(value) {
            if (field == value) return
            field = value
            query = ChatQuery(value)
        }

    private fun queryFor(text: String) = if (text == lastSearch) query else ChatQuery(text)

    @JvmStatic fun matches(message: String) = query.matches(message)
    val invalidRegex get() = query.invalid

    @JvmStatic
    fun filterMessages(text: String, list: List<ChatLine>): List<ChatLine>? {
        val chatTabMessages = filterChatTabMessages(text)
        if (chatTabMessages != null) {
            return chatTabMessages
        }
        return filterMessages2(text, list)
    }

    @JvmStatic
    fun filterMessages2(text: String, list: List<ChatLine>): List<ChatLine>? {
        if (text.isBlank()) return list
        // setChatLine invalidates on arrival, but clear/delete can shrink the list directly.
        if (cachedRows !== list || cachedSize != list.size) {
            cache.invalidateAll()
            cachedRows = list
            cachedSize = list.size
        }
        cache.getIfPresent(text)?.let { return it }
        val result = queryFor(text).filter(list,
            { (it as? ChatLineHook)?.`chatting$getFullMessage`() ?: it },
            { it.chatComponent.unformattedText })
        cache.put(text, result)
        return result
    }

    @JvmStatic
    fun filterChatTabMessages(text: String): List<ChatLine>? {
        val currentTabs = currentTabs.firstOrNull()
        if (currentTabs?.messages?.isEmpty() == false) {
            val list: MutableList<ChatLine> = ArrayList()
            for (message in currentTabs.messages?: emptyList()) {
                ChatHook.lineVisible = true
                list.add(ChatLine(0, ChatComponentText(message), 0))
                ChatHook.lineVisible = false
            }
            return queryFor(text).filter(list, { it }, { it.chatComponent.unformattedText })
        }
        return null
    }
}