package dev.rolypolyvole.slimesmp.mechanics

import com.mojang.authlib.GameProfile
import dev.rolypolyvole.slimesmp.SlimeSMPMod.Companion.mm
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import java.util.UUID

object PrivateMessages {
    private const val CHAT_TIMEOUT_TICKS = 3 * 60 * 20

    private val conversations = mutableMapOf<UUID, UUID>()
    private val openChats = mutableMapOf<UUID, OpenChat>()

    fun tick(server: MinecraftServer) {
        for ([uuid, chat] in openChats.toMap()) {
            if (server.tickCount - chat.lastUsed < CHAT_TIMEOUT_TICKS) continue

            server.playerList.getPlayer(uuid)?.let(::closeChat)
        }
    }

    fun send(sender: ServerPlayer, target: ServerPlayer, text: String): Boolean {
        if (sender == target) {
            sender.sendSystemMessage(mm("<red>You can't message yourself.</red>"))
            return false
        }

        sender.sendSystemMessage(format("To", target, text))
        target.sendSystemMessage(format("From", sender, text))

        conversations[sender.uuid] = target.uuid
        conversations[target.uuid] = sender.uuid

        refreshChat(sender, target)
        refreshChat(target, sender)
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

    fun openChat(player: ServerPlayer, target: ServerPlayer): Boolean {
        if (player == target) {
            player.sendSystemMessage(mm("<red>You can't message yourself.</red>"))
            return false
        }

        openChats[player.uuid] = OpenChat(target.gameProfile, player.level().server.tickCount)
        player.sendSystemMessage(mm("<gray>You are now chatting with <light_purple>${target.gameProfile.name}</light_purple>. Use /msg to leave.</gray>"))
        return true
    }

    fun closeChat(player: ServerPlayer): Boolean {
        if (!leaveChat(player)) return false

        player.sendSystemMessage(mm("<gray>You are back in the main chat.</gray>"))
        return true
    }

    fun leaveChat(player: ServerPlayer): Boolean = openChats.remove(player.uuid) != null

    fun redirectChat(sender: ServerPlayer, text: String): Boolean {
        val profile = openChats[sender.uuid]?.target ?: return false
        val target = sender.level().server.playerList.getPlayer(profile.id)

        if (target == null) {
            sender.sendSystemMessage(mm("<red>${profile.name} isn't online.</red>"))
            closeChat(sender)
        } else {
            send(sender, target, text)
        }

        return true
    }

    private fun refreshChat(player: ServerPlayer, partner: ServerPlayer) {
        val chat = openChats[player.uuid] ?: return

        if (chat.target.id == partner.uuid) {
            openChats[player.uuid] = chat.copy(lastUsed = player.level().server.tickCount)
        }
    }

    private fun format(direction: String, player: ServerPlayer, text: String): Component = Component.empty()
        .append(Component.literal("$direction ").withStyle(ChatFormatting.LIGHT_PURPLE).append(player.displayName))
        .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
        .append(Component.literal(text))

    private data class OpenChat(val target: GameProfile, val lastUsed: Int)
}
