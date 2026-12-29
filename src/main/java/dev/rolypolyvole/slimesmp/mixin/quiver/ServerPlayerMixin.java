package dev.rolypolyvole.slimesmp.mixin.quiver;

import dev.rolypolyvole.slimesmp.mechanics.Quiver;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.portal.TeleportTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Unique
    private ItemStack sentQuiverArrow = ItemStack.EMPTY;

    @Inject(method = "tick", at = @At("TAIL"))
    private void sendQuiverArrow(CallbackInfo info) {
        sentQuiverArrow = Quiver.sendHiddenArrow((ServerPlayer) ((Object) this), sentQuiverArrow);
    }

    @Inject(
            method = "teleport(Lnet/minecraft/world/level/portal/TeleportTransition;)Lnet/minecraft/server/level/ServerPlayer;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;sendAllPlayerInfo(Lnet/minecraft/server/level/ServerPlayer;)V")
    )
    private void resendQuiverArrow(TeleportTransition transition, CallbackInfoReturnable<ServerPlayer> info) {
        sentQuiverArrow = ItemStack.EMPTY;
    }
}
