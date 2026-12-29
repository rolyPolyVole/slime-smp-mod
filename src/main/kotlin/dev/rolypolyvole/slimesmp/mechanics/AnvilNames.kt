package dev.rolypolyvole.slimesmp.mechanics

import dev.rolypolyvole.slimesmp.SlimeSMPMod
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

object AnvilNames {
    private val miniMessage = MiniMessage.builder()
        .tags(TagResolver.resolver(
            StandardTags.color(),
            StandardTags.decorations(),
            StandardTags.gradient(),
            StandardTags.rainbow(),
            StandardTags.reset()
        ))
        .build()

    @JvmStatic
    fun format(name: String): MutableComponent {
        val formatted = SlimeSMPMod.adventure().nonWrappingSerializer().serialize(miniMessage.deserialize(name))

        return if (formatted.string.isBlank()) Component.literal(name) else formatted.copy()
    }
}
