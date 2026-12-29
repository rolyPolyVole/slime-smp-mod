package dev.rolypolyvole.slimesmp.mixin.slime;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobMixin {

    @Inject(method = "getAttackBoundingBox", at = @At("RETURN"), cancellable = true)
    private void extendSlimeAttackRange(double horizontalExpansion, CallbackInfoReturnable<AABB> info) {
        Mob self = (Mob) ((Object) this);

        if (self instanceof AbstractCubeMob cubeMob && cubeMob.getSize() == 8) {
            info.setReturnValue(info.getReturnValue().inflate(1.0, 0.0, 1.0));
        }
    }
}
