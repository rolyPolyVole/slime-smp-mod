package dev.rolypolyvole.slimesmp.mixin.snowgolem;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableBallProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ThrowableBallProjectile.class)
public abstract class ThrowableBallProjectileMixin extends ThrowableItemProjectile {

    public ThrowableBallProjectileMixin(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
        super(entityType, level);
    }

    @Redirect(
            method = "onHitEntity",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z")
    )
    private boolean damageOnHit(Entity entity, ServerLevel level, DamageSource source, float amount) {
        boolean isSnowball = getType() == EntityTypes.SNOWBALL;

        if (entity instanceof SnowGolem golem) {
            if (isSnowball) golem.setHealth(golem.getHealth() + 1.0F);

            return false;
        }

        if (!isSnowball) return entity.hurtServer(level, source, amount);

        float damage = getOwner() instanceof SnowGolem ? amount + 1.5F : amount;
        boolean isHurt = entity.hurtServer(level, source, damage);

        if (isOnFire()) {
            entity.setRemainingFireTicks(100);
        }

        return isHurt;
    }
}
