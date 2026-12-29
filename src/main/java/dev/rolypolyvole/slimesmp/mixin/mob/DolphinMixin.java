package dev.rolypolyvole.slimesmp.mixin.mob;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Dolphin.class)
public abstract class DolphinMixin extends AgeableWaterCreature {

    protected DolphinMixin(EntityType<? extends AgeableWaterCreature> type, Level level) {
        super(type, level);
    }

    @Override
    public int getNoActionTime() {
        return 0;
    }

    @Override
    protected int decreaseAirSupply(int currentSupply) {
        return currentSupply > 0 ? currentSupply - 1 : getMaxAirSupply();
    }

    @Redirect(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/dolphin/Dolphin;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)V")
    )
    private void preventDryingOut(Dolphin dolphin, DamageSource source, float damage) {
    }
}
