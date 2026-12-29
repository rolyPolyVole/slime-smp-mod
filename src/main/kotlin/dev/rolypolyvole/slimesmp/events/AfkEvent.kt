package dev.rolypolyvole.slimesmp.events

import dev.rolypolyvole.slimesmp.mechanics.Afk
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents

class AfkEvent : ModEvent {
    override fun register() {
        ServerTickEvents.END_SERVER_TICK.register(Afk::tick)
        ServerPlayConnectionEvents.DISCONNECT.register { listener, _ -> Afk.forget(listener.player) }
    }
}
