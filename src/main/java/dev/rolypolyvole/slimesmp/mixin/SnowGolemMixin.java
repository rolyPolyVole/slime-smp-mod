package dev.rolypolyvole.slimesmp.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SnowGolem.class)
public abstract class SnowGolemMixin extends AbstractGolem {

    protected SnowGolemMixin(EntityType<? extends AbstractGolem> entityType, Level level) {
        super(entityType, level);
    }

    @Redirect(
            method = "registerGoals",
            at = @At(value = "NEW", target = "net/minecraft/world/entity/ai/goal/RangedAttackGoal")
    )
    private RangedAttackGoal fasterAttackGoal(RangedAttackMob mob, double speedModifier, int attackInterval, float attackRadius) {
        return new RangedAttackGoal(mob, speedModifier, () -> tickCount % 4 == 2 ? 2 : 1, (int) (attackRadius * 3.0));
    }

    @Inject(method = "rangedAttackUncertainty", at = @At("RETURN"), cancellable = true)
    private void improveAccuracy(Level level, CallbackInfoReturnable<Float> info) {
        info.setReturnValue(6.0F);
    }

    @Inject(method = "createAttributes", at = @At("RETURN"), cancellable = true)
    private static void modifyAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> info) {
        info.setReturnValue(info.getReturnValue()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
        );
    }
}
