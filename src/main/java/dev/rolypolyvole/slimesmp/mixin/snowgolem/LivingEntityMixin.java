package dev.rolypolyvole.slimesmp.mixin.snowgolem;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Unique
    private static final double GOLEM_SNOWBALL_KNOCKBACK = 0.3;

    @Unique
    private static final int SNOWBALL_IMMUNITY_TICKS = 4;

    @Unique
    private static final int SNOWBALL_IMPACT_INTERVAL = 8;

    @Unique
    private static final int INVINCIBLE_COOLDOWN = 20;

    @Shadow
    public int damageCooldownTime;

    @Shadow
    protected float lastHurt;

    @Unique
    private long snowballImmuneUntil;

    @Unique
    private long nextSnowballImpact;

    @WrapMethod(method = "hurtServer")
    private boolean shortenSnowballCooldown(ServerLevel level, DamageSource source, float damage, Operation<Boolean> original) {
        if (damage <= 0.0F || !(source.getDirectEntity() instanceof Snowball)) return original.call(level, source, damage);

        long gameTime = level.getGameTime();
        if (gameTime < snowballImmuneUntil) return false;

        int previousCooldown = damageCooldownTime;
        float previousDamage = lastHurt;

        boolean isImpact = gameTime >= nextSnowballImpact;
        damageCooldownTime = isImpact ? 0 : INVINCIBLE_COOLDOWN;
        lastHurt = 0.0F;

        boolean isHurt = original.call(level, source, damage);

        damageCooldownTime = previousCooldown;
        lastHurt = previousDamage;

        if (isHurt) {
            snowballImmuneUntil = gameTime + SNOWBALL_IMMUNITY_TICKS;
            if (isImpact) nextSnowballImpact = gameTime + SNOWBALL_IMPACT_INTERVAL;
        }

        return isHurt;
    }

    @WrapOperation(
            method = "dealDefaultKnockback",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDDLnet/minecraft/world/damagesource/DamageSource;F)V")
    )
    private void reduceGolemSnowballKnockback(LivingEntity entity, double power, double xd, double zd, DamageSource source, float damage, Operation<Void> original) {
        boolean isGolemSnowball = source.getDirectEntity() instanceof Snowball && source.getEntity() instanceof SnowGolem;

        original.call(entity, isGolemSnowball ? GOLEM_SNOWBALL_KNOCKBACK : power, xd, zd, source, damage);
    }
}
