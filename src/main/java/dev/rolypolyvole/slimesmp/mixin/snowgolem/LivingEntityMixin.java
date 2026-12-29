package dev.rolypolyvole.slimesmp.mixin.snowgolem;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Shadow
    public int damageCooldownTime;

    @Shadow
    protected float lastHurt;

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
