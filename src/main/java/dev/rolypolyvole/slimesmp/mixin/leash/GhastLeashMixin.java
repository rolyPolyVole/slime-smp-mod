package dev.rolypolyvole.slimesmp.mixin.leash;

import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.monster.Ghast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({HappyGhast.class, Ghast.class})
public abstract class GhastLeashMixin {

    @Inject(method = "leashSnapDistance", at = @At("RETURN"), cancellable = true)
    private void increaseSnapDistance(CallbackInfoReturnable<Double> info) {
        info.setReturnValue(20.0);
    }
}
