package org.polyfrost.chatting.chat

import com.google.re2j.Pattern
import com.google.re2j.PatternSyntaxException

/** A query is compiled once, never per displayed row. */
class ChatQuery(val text: String) {
    private val regex = text.startsWith("re:", ignoreCase = true)
    private val literal = text.removePrefix("text:")
    private val pattern = if (regex) try {
        Pattern.compile(text.substring(3), Pattern.CASE_INSENSITIVE)
    } catch (_: PatternSyntaxException) {
        null
    } else null

    val invalid = regex && pattern == null

    fun matches(message: String): Boolean {
        val plain = formatting.replace(message, "")
        return if (regex) pattern?.matcher(plain)?.find() == true
        else plain.contains(literal, ignoreCase = true)
    }

    // Vanilla inserts wrapped rows together, newest first. Compare parent identity,
    // never timestamps or sender names (separate messages can share both).
    fun <T : Any> filter(rows: List<T>, parent: (T) -> T, content: (T) -> String): List<T> {
        if (text.isBlank()) return rows
        var previous: T? = null
        var keep = false
        return rows.filter { row ->
            val source = parent(row)
            if (source !== previous) {
                previous = source
                keep = matches(content(source))
            }
            keep
        }
    }

    companion object {
        private val formatting = Regex("§[0-9a-fk-or]", RegexOption.IGNORE_CASE)
    }
}
