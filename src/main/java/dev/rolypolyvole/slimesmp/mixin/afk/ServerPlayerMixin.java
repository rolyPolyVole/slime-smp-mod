package dev.rolypolyvole.slimesmp.mixin.afk;

import dev.rolypolyvole.slimesmp.mechanics.Afk;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Inject(method = "getTabListDisplayName", at = @At("RETURN"), cancellable = true)
    private void showAfkInTabList(CallbackInfoReturnable<Component> info) {
        Component name = Afk.tabListName((ServerPlayer) ((Object) this));

        if (name != null) {
            info.setReturnValue(name);
        }
    }
}
