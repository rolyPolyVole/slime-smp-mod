package dev.rolypolyvole.slimesmp.mixin.message;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Player.class)
public abstract class PlayerMixin {

    @ModifyReturnValue(method = "decorateDisplayNameComponent", at = @At("RETURN"))
    private MutableComponent suggestMessageCommand(MutableComponent name) {
        String command = "/msg " + ((Player) ((Object) this)).getGameProfile().name() + " ";

        return name.withStyle(style -> style.withClickEvent(new ClickEvent.SuggestCommand(command)));
    }
}
