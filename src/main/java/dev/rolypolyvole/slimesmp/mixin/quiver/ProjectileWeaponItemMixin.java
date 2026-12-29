package dev.rolypolyvole.slimesmp.mixin.quiver;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.rolypolyvole.slimesmp.mechanics.Quiver;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ProjectileWeaponItem.class)
public abstract class ProjectileWeaponItemMixin {

    @WrapMethod(method = "useAmmo")
    private static ItemStack useAmmoFromQuiver(ItemStack weapon, ItemStack projectile, LivingEntity holder, boolean forceInfinite, Operation<ItemStack> original) {
        if (!(holder instanceof Player player) || Quiver.isLoose(player, projectile)) {
            return original.call(weapon, projectile, holder, forceInfinite);
        }

        ItemStack initial = projectile.copy();
        ItemStack used = original.call(weapon, projectile, holder, forceInfinite);
        int usedCount = initial.getCount() - projectile.getCount();

        if (usedCount > 0) {
            Quiver.removeProjectiles(player, initial, usedCount);
        }

        return used;
    }
}
