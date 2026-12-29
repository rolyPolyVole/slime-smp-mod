package dev.rolypolyvole.slimesmp.commands

import com.mojang.brigadier.context.CommandContext
import dev.rolypolyvole.slimesmp.SlimeSMPMod.Companion.mm
import dev.rolypolyvole.slimesmp.mechanics.PrivateMessages
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.StringArgument
import net.minecraft.commands.suggestions.SuggestionContext
import net.minecraft.commands.suggestions.SuggestionProviders
import net.minecraft.server.level.ServerPlayer

class MessageCommand {
    private val names = listOf("message", "msg")
    private val playerNames = SuggestionProviders.serverOnly { _, context, builder ->
        SuggestionContext.suggest(context.source.onlinePlayerNames(), builder)
    }

    fun register() {
        CommandRegistrationCallback.EVENT.register { dispatcher, _, environment ->
            if (!environment.includeDedicated) return@register

            for (name in names) {
                val message = Commands
                    .argument("message", StringArgument.greedyString())
                    .executes(this::onExecution)

                val player = Commands
                    .argument("player", StringArgument.word())
                    .suggests(playerNames)
                    .executes(this::openChat)
                    .then(message)

                val command = Commands
                    .literal(name)
                    .executes(this::closeChat)
                    .then(player)

                dispatcher.register(command)
            }
        }
    }

    private fun onExecution(context: CommandContext<CommandSourceStack>): Int {
        val sender = context.source.playerOrException
        val target = findTarget(context) ?: return 0

        return if (PrivateMessages.send(sender, target, StringArgument.getString(context, "message"))) 1 else 0
    }

    private fun openChat(context: CommandContext<CommandSourceStack>): Int {
        val player = context.source.playerOrException
        val target = findTarget(context) ?: return 0

        return if (PrivateMessages.openChat(player, target)) 1 else 0
    }

    private fun closeChat(context: CommandContext<CommandSourceStack>): Int {
        if (PrivateMessages.closeChat(context.source.playerOrException)) return 1

        context.source.sendSystemMessage(mm("<gray>/msg <player> [message]</gray>"))
        return 0
    }

    private fun findTarget(context: CommandContext<CommandSourceStack>): ServerPlayer? {
        val name = StringArgument.getString(context, "player")
        val target = context.source.server.playerList.getPlayerByName(name)

        if (target == null) context.source.sendSystemMessage(mm("<red>$name isn't online.</red>"))

        return target
    }
}
