package dev.rolypolyvole.slimesmp.events

import dev.rolypolyvole.slimesmp.mechanics.PrivateMessages
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents

class PrivateChatEvent : ModEvent {
    override fun register() {
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register { message, sender, _ ->
            !PrivateMessages.redirectChat(sender, message.signedContent())
        }

        ServerTickEvents.END_SERVER_TICK.register(PrivateMessages::tick)
        ServerPlayConnectionEvents.DISCONNECT.register { listener, _ -> PrivateMessages.leaveChat(listener.player) }
    }
}
