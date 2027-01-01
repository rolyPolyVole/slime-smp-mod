package dev.rolypolyvole.slimesmp.mixin.slime;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @WrapWithCondition(
            method = "postHurtEnemy",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V")
    )
    private boolean keepDurabilityOnFilledSulfurCubes(ItemStack item, int amount, LivingEntity owner, EquipmentSlot slot, @Local(argsOnly = true, ordinal = 0) LivingEntity target) {
        return !(target instanceof SulfurCube cube && cube.hasBodyItem());
    }
}
