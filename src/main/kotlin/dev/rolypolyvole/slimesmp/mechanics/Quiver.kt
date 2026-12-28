package dev.rolypolyvole.slimesmp.mechanics

import net.minecraft.core.component.DataComponents
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.ProjectileWeaponItem
import net.minecraft.world.item.component.BundleContents
import java.util.function.Predicate

object Quiver {
    @JvmStatic
    fun findProjectile(player: Player, weapon: ItemStack): ItemStack {
        val weaponItem = weapon.item as? ProjectileWeaponItem ?: return ItemStack.EMPTY

        return findProjectile(player, weaponItem.allSupportedProjectiles)
    }

    @JvmStatic
    fun isLoose(player: Player, projectile: ItemStack): Boolean = player.inventory.any { it === projectile }

    @JvmStatic
    fun removeProjectiles(player: Player, projectile: ItemStack, count: Int) {
        for (bundle in stacksInOrder(player)) {
            val stacks = contentsOf(bundle)?.itemCopies()?.toList() ?: continue
            val stack = stacks.find { ItemStack.isSameItemSameComponents(it, projectile) } ?: continue

            stack.shrink(count)

            val remaining = stacks.filterNot { it.isEmpty }.map(ItemStackTemplate::fromNonEmptyStack)
            bundle.set(DataComponents.BUNDLE_CONTENTS, BundleContents(remaining))
            return
        }
    }

    @JvmStatic
    fun sendHiddenArrow(player: ServerPlayer, lastSent: ItemStack): ItemStack {
        val arrow = findProjectile(player, ProjectileWeaponItem.ARROW_ONLY).copyWithCount(1)
        if (ItemStack.matches(arrow, lastSent)) return lastSent

        player.connection.send(ClientboundSetPlayerInventoryPacket(Inventory.SLOT_SADDLE, arrow))
        return arrow
    }

    private fun findProjectile(player: Player, supported: Predicate<ItemStack>): ItemStack =
        stacksInOrder(player).firstNotNullOfOrNull { bundle ->
            contentsOf(bundle)?.itemCopies()?.toList()?.find(supported::test)
        } ?: ItemStack.EMPTY

    private fun stacksInOrder(player: Player): List<ItemStack> = buildList {
        add(player.offhandItem)
        addAll(player.inventory)
    }

    private fun contentsOf(stack: ItemStack): BundleContents? =
        stack.get(DataComponents.BUNDLE_CONTENTS)?.takeUnless { it.isEmpty }
}
