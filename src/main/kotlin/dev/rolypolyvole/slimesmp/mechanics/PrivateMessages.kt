package dev.rolypolyvole.slimesmp.mechanics

import dev.rolypolyvole.slimesmp.SlimeSMPMod.Companion.mm
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import java.util.UUID

object PrivateMessages {
    private val conversations = mutableMapOf<UUID, UUID>()

    fun send(sender: ServerPlayer, target: ServerPlayer, text: String): Boolean {
        if (sender == target) {
            sender.sendSystemMessage(mm("<red>You can't message yourself.</red>"))
            return false
        }

        sender.sendSystemMessage(format("To", target, text))
        target.sendSystemMessage(format("From", sender, text))

        conversations[sender.uuid] = target.uuid
        conversations[target.uuid] = sender.uuid
        return true
    }

    fun reply(sender: ServerPlayer, text: String): Boolean {
        val target = conversations[sender.uuid]?.let(sender.level().server.playerList::getPlayer)

        if (target == null) {
            sender.sendSystemMessage(mm("<red>You have nobody to reply to.</red>"))
            return false
        }

        return send(sender, target, text)
    }

    private fun format(direction: String, player: ServerPlayer, text: String): Component = Component.empty()
        .append(Component.literal("$direction ").withStyle(ChatFormatting.LIGHT_PURPLE).append(player.displayName))
        .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
        .append(Component.literal(text))
}
