package dev.rolypolyvole.slimesmp.mixin.mob;

import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Rabbit.class)
public abstract class RabbitMixin {

    @Shadow
    protected abstract void setVariant(Rabbit.Variant variant);

    @Inject(method = "finalizeSpawn", at = @At("RETURN"))
    private void spawnKillerBunny(CallbackInfoReturnable<SpawnGroupData> info) {
        if (Math.random() < 0.01) {
            setVariant(Rabbit.Variant.EVIL);
        }
    }
}
