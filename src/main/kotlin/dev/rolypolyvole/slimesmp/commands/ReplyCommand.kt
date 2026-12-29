package dev.rolypolyvole.slimesmp.commands

import com.mojang.brigadier.context.CommandContext
import dev.rolypolyvole.slimesmp.SlimeSMPMod.Companion.mm
import dev.rolypolyvole.slimesmp.mechanics.PrivateMessages
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.StringArgument

class ReplyCommand {
    private val names = listOf("reply", "r")

    fun register() {
        CommandRegistrationCallback.EVENT.register { dispatcher, _, environment ->
            if (!environment.includeDedicated) return@register

            for (name in names) {
                val message = Commands
                    .argument("message", StringArgument.greedyString())
                    .executes(this::onExecution)

                val command = Commands
                    .literal(name)
                    .executes(this::showUsage)
                    .then(message)

                dispatcher.register(command)
            }
        }
    }

    private fun onExecution(context: CommandContext<CommandSourceStack>): Int {
        val sender = context.source.playerOrException

        return if (PrivateMessages.reply(sender, StringArgument.getString(context, "message"))) 1 else 0
    }

    private fun showUsage(context: CommandContext<CommandSourceStack>): Int {
        context.source.sendSystemMessage(mm("<gray>/r <message></gray>"))
        return 0
    }
}
