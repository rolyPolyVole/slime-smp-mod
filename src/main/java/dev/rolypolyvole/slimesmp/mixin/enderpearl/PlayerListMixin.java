package dev.rolypolyvole.slimesmp.mixin.enderpearl;

import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerList.class)
public abstract class PlayerListMixin {

    @Redirect(
            method = "remove",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/throwableitemprojectile/ThrownEnderpearl;setRemoved(Lnet/minecraft/world/entity/Entity$RemovalReason;)V")
    )
    private void keepEnderPearl(ThrownEnderpearl enderPearl, Entity.RemovalReason reason) {
    }
}
