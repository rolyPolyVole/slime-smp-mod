package dev.rolypolyvole.slimesmp.commands

import com.mojang.brigadier.context.CommandContext
import dev.rolypolyvole.slimesmp.mechanics.Afk
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands

class AfkCommand {
    private val name = "afk"

    fun register() {
        CommandRegistrationCallback.EVENT.register { dispatcher, _, environment ->
            if (!environment.includeDedicated) return@register

            val command = Commands
                .literal(name)
                .executes(this::onExecution)

            dispatcher.register(command)
        }
    }

    private fun onExecution(context: CommandContext<CommandSourceStack>): Int {
        Afk.toggle(context.source.playerOrException)
        return 1
    }
}
