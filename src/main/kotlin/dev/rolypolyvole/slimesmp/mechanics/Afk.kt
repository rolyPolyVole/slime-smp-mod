package dev.rolypolyvole.slimesmp.mechanics

import dev.rolypolyvole.slimesmp.SlimeSMPMod.Companion.mm
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.scores.PlayerTeam
import java.util.UUID

object Afk {
    private val afkPlayers = mutableMapOf<UUID, Camera>()

    fun toggle(player: ServerPlayer) {
        if (player.uuid in afkPlayers) stop(player) else start(player)
    }

    fun tick(server: MinecraftServer) {
        for ([uuid, camera] in afkPlayers.toMap()) {
            val player = server.playerList.getPlayer(uuid) ?: continue

            if (player.yRot != camera.yaw || player.xRot != camera.pitch) stop(player)
        }
    }

    fun forget(player: ServerPlayer) {
        afkPlayers.remove(player.uuid)
    }

    @JvmStatic
    fun tabListName(player: ServerPlayer): Component? {
        if (player.uuid !in afkPlayers) return null

        return Component.empty()
            .append(mm("<gray>AFK </gray>"))
            .append(PlayerTeam.formatNameForTeam(player.team, player.name))
    }

    private fun start(player: ServerPlayer) {
        afkPlayers[player.uuid] = Camera(player.yRot, player.xRot)
        announce(player, "is now AFK")
    }

    private fun stop(player: ServerPlayer) {
        afkPlayers.remove(player.uuid)
        announce(player, "is no longer AFK")
    }

    private fun announce(player: ServerPlayer, status: String) {
        val playerList = player.level().server.playerList

        playerList.broadcastAll(ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME, player))
        playerList.broadcastSystemMessage(mm("<gray>${player.gameProfile.name} $status</gray>"), false)
    }

    private data class Camera(val yaw: Float, val pitch: Float)
}
