package dev.rolypolyvole.slimesmp.mixin.quiver;

import dev.rolypolyvole.slimesmp.mechanics.Quiver;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin {

    @Inject(method = "getProjectile", at = @At("RETURN"), cancellable = true)
    private void getProjectileFromQuiver(ItemStack heldWeapon, CallbackInfoReturnable<ItemStack> info) {
        if (info.getReturnValue().isEmpty()) {
            info.setReturnValue(Quiver.findProjectile((Player) ((Object) this), heldWeapon));
        }
    }
}
