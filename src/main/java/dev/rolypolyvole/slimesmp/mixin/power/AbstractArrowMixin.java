package dev.rolypolyvole.slimesmp.mixin.power;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractArrow.class)
public abstract class AbstractArrowMixin {

    @Unique
    private static final float MINIMUM_CRIT_ROLL_PER_LEVEL = 0.1F;

    @WrapOperation(
            method = "onHitEntity",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I")
    )
    private int raiseMinimumCritRoll(RandomSource random, int bound, Operation<Integer> original) {
        AbstractArrow self = (AbstractArrow) ((Object) this);
        ItemStack weapon = self.getWeaponItem();
        if (weapon == null) return original.call(random, bound);

        Holder<Enchantment> power = self.level().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.POWER);

        int level = EnchantmentHelper.getItemEnchantmentLevel(power, weapon);
        if (level == 0) return original.call(random, bound);

        float minimumRoll = Math.min(level * MINIMUM_CRIT_ROLL_PER_LEVEL, 1.0F);
        float roll = minimumRoll + random.nextFloat() * (1.0F - minimumRoll);

        return Math.min((int) (roll * bound), bound - 1);
    }
}
