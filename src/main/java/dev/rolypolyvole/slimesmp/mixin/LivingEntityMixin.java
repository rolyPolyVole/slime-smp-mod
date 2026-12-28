package dev.rolypolyvole.slimesmp.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Shadow
    public int damageCooldownTime;

    @Shadow
    protected float lastHurt;

    @ModifyVariable(
            method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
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

    @WrapMethod(method = "hurtServer")
    private boolean ignoreDamageCooldown(ServerLevel level, DamageSource source, float damage, Operation<Boolean> original) {
        if (damage <= 0.0F || !(source.getDirectEntity() instanceof Snowball)) return original.call(level, source, damage);

        int previousCooldown = damageCooldownTime;
        float previousDamage = lastHurt;

        damageCooldownTime = 0;
        boolean isHurt = original.call(level, source, damage);

        damageCooldownTime = previousCooldown;
        lastHurt = previousDamage;

        return isHurt;
    }
}
