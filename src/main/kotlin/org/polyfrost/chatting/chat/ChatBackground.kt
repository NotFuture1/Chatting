package org.polyfrost.chatting.chat

import net.minecraft.client.Minecraft
import org.polyfrost.chatting.Chatting
import org.polyfrost.chatting.config.ChattingConfig
import org.polyfrost.chatting.hud.ChatWindowHud

object ChatBackground {

    // scales the configured alpha by the vanilla one so opacity settings and message fading still apply
    @JvmStatic
    fun tint(color: Int): Int {
        if (!ChattingConfig.modEnabled) return color
        //~ if <26.2 'gui.hud.chat' -> 'gui.chat'
        val focused = Chatting.peeking || ChatWindowHud.isEditing() || Minecraft.getInstance().gui.hud.chat.isChatFocused
        val configured = (
            if (focused || !ChattingConfig.separateUnfocusedBackground) ChattingConfig.chatBackgroundColor
            else ChattingConfig.unfocusedChatBackgroundColor
            ).argb
        val alpha = (color ushr 24) * (configured ushr 24) / 255
        return (alpha shl 24) or (configured and 0xFFFFFF)
    }
}
