package dev.rolypolyvole.slimesmp

import dev.rolypolyvole.slimesmp.commands.AfkCommand
import dev.rolypolyvole.slimesmp.commands.FlexCommand
import dev.rolypolyvole.slimesmp.commands.MessageCommand
import dev.rolypolyvole.slimesmp.commands.ReplyCommand
import dev.rolypolyvole.slimesmp.events.AfkEvent
import dev.rolypolyvole.slimesmp.events.PrivateChatEvent
import dev.rolypolyvole.slimesmp.events.RuinedPortalLootEvent
import net.fabricmc.api.DedicatedServerModInitializer
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences
import net.kyori.adventure.text.minimessage.MiniMessage
import net.minecraft.network.chat.Component

class SlimeSMPMod : DedicatedServerModInitializer {
    override fun onInitializeServer() {
        println("Slime SMP Mod initialized!")

        ServerLifecycleEvents.SERVER_STARTING.register { adventure = MinecraftServerAudiences.of(it) }
        ServerLifecycleEvents.SERVER_STOPPED.register { adventure = null }

        AfkEvent().register()
        PrivateChatEvent().register()
        RuinedPortalLootEvent().register()

        AfkCommand().register()
        FlexCommand().register()
        MessageCommand().register()
        ReplyCommand().register()
    }

    companion object {
        var adventure: MinecraftServerAudiences? = null
            private set

        fun adventure(): MinecraftServerAudiences =
            adventure ?: throw IllegalStateException("Tried to access Adventure without a running server!")

        fun mm(miniMessage: String): Component =
            adventure().asNative(MiniMessage.miniMessage().deserialize(miniMessage))
    }
}
