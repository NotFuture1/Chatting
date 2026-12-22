import org.polyfrost.chatting.chat.ChatQuery

private class Row(val text: String, val source: Row? = null)

fun main() {
    val start = "§b[MVP+] Teeky: yeah i know its true but i eally dojt like poineapple on"
    val end = "pizza because it sucks and tastes bad."
    val original = Row("$start $end")
    val wrapped = listOf(Row(end, original), Row(start, original))
    val rows = listOf(Row("another player")) + wrapped + Row("next message")
    fun search(text: String) = ChatQuery(text).filter(rows, { it.source ?: it }, { it.text })
    for (query in listOf("poineapple", "SUCKS", "on pizza", "[MVP+]", "re:Teeky:.*pizza", "re:poineapple|pizza")) {
        check(search(query) == wrapped) { query }
    }
    check(search("another player") == rows.take(1))
    check(search("bad. next").isEmpty())
    check(search("") === rows)
    check(ChatQuery("re:[").invalid && search("re:[").isEmpty())
    check(ChatQuery("text:re:").matches("re: hello"))
    check(!ChatQuery("re:(a+)+$").matches("a".repeat(10000) + "!"))
    println("Full-message search checks passed")
}
