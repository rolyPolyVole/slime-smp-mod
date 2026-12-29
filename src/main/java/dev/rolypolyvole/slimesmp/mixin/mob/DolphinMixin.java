package dev.rolypolyvole.slimesmp.mixin.mob;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Dolphin.class)
public abstract class DolphinMixin extends AgeableWaterCreature {

    protected DolphinMixin(EntityType<? extends AgeableWaterCreature> type, Level level) {
        super(type, level);
    }

    @Override
    public int getNoActionTime() {
        return 0;
    }
}
