package dev.rolypolyvole.slimesmp.mixin.invisibility;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @ModifyVariable(
            method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"),
            argsOnly = true,
            name = "newEffect"
    )
    private MobEffectInstance hideInvisibilityParticles(MobEffectInstance newEffect) {
        if (newEffect.getEffect().equals(MobEffects.INVISIBILITY) && newEffect.isVisible()) {
            return new MobEffectInstance(
                    newEffect.getEffect(),
                    newEffect.getDuration(),
                    newEffect.getAmplifier(),
                    newEffect.isAmbient(),
                    false,
                    newEffect.showIcon()
            );
        }

        return newEffect;
    }
}
