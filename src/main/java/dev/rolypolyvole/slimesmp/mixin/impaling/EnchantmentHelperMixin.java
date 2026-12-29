package dev.rolypolyvole.slimesmp.mixin.impaling;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {

    @Inject(method = "modifyDamage", at = @At("RETURN"), cancellable = true)
    private static void impaleWetEntities(ServerLevel serverLevel, ItemStack itemStack, Entity victim, DamageSource damageSource, float damage, CallbackInfoReturnable<Float> info) {
        if (!victim.isInWaterOrRain() || victim.is(EntityTypeTags.SENSITIVE_TO_IMPALING)) return;

        Holder<Enchantment> impaling = serverLevel.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.IMPALING);

        int level = EnchantmentHelper.getItemEnchantmentLevel(impaling, itemStack);

        info.setReturnValue(info.getReturnValue() + level * 2.5F);
    }
}
