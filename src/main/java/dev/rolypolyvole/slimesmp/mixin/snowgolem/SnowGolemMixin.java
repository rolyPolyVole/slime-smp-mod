package dev.rolypolyvole.slimesmp.mixin.snowgolem;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.IceBall;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SnowGolem.class)
public abstract class SnowGolemMixin extends AbstractGolem {

    @Shadow
    public abstract float rangedAttackUncertainty(Level level);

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

    @Inject(method = "performRangedAttack", at = @At("HEAD"), cancellable = true)
    private void throwIceBall(LivingEntity target, float power, CallbackInfo info) {
        if (!(level() instanceof ServerLevel level) || getRandom().nextFloat() >= iceBallChance()) return;

        ItemStack stack = new ItemStack(Items.ICE_BALL);
        IceBall iceBall = new IceBall(level, this, stack);

        double x = target.getX() - getX();
        double z = target.getZ() - getZ();
        double y = target.getEyeY() - 1.1 - iceBall.getY() + Math.sqrt(x * x + z * z) * 0.2;

        Projectile.spawnProjectileUsingShoot(iceBall, level, stack, x, y, z, 1.6F, rangedAttackUncertainty(level));
        playSound(SoundEvents.ICE_BALL_THROW, 1.0F, 0.4F / (getRandom().nextFloat() * 0.4F + 0.8F));

        info.cancel();
    }

    @Unique
    private float iceBallChance() {
        float temperature = level().getBiome(blockPosition()).value().getBaseTemperature();

        return Math.max(0.0F, (1.0F - temperature) * 0.2F);
    }

    @Inject(method = "createAttributes", at = @At("RETURN"), cancellable = true)
    private static void modifyAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> info) {
        info.setReturnValue(info.getReturnValue()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
        );
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void healFromSnow(CallbackInfo info) {
        if (level().isClientSide() || tickCount % 40 != 0) return;

        if (level().precipitationAt(blockPosition()) == Biome.Precipitation.SNOW) {
            heal(1.0F);
        }
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void freezeWaterBelow(CallbackInfo info) {
        if (!(level() instanceof ServerLevel level) || !level.getGameRules().get(GameRules.MOB_GRIEFING)) return;
        if (!level.getFluidState(blockPosition()).isEmpty()) return;

        BlockPos below = blockPosition().below();
        BlockState ice = Blocks.FROSTED_ICE.defaultBlockState();
        boolean isWaterSource = level.getBlockState(below).is(Blocks.WATER) && level.getFluidState(below).isSource();

        if (isWaterSource && level.isUnobstructed(ice, below, CollisionContext.empty())) {
            level.setBlockAndUpdate(below, ice);
        }
    }

    @WrapOperation(
            method = "aiStep",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z")
    )
    private boolean scheduleSnowMelting(Level level, BlockPos pos, BlockState snow, Operation<Boolean> original) {
        boolean isPlaced = original.call(level, pos, snow);

        if (isPlaced) {
            level.scheduleTick(pos, snow.getBlock(), getRandom().nextIntBetweenInclusive(20 * 20, 40 * 20));
        }

        return isPlaced;
    }
}
