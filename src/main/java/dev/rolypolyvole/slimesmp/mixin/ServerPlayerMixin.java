package dev.rolypolyvole.slimesmp.mixin;

import dev.rolypolyvole.slimesmp.mechanics.Afk;
import dev.rolypolyvole.slimesmp.mechanics.Quiver;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Unique
    private static final String STAYS_IN_WORLD_TAG = "slime_smp_stays_in_world";

    @Unique
    private ItemStack sentQuiverArrow = ItemStack.EMPTY;

    @Inject(method = "tick", at = @At("TAIL"))
    private void sendQuiverArrow(CallbackInfo info) {
        sentQuiverArrow = Quiver.sendHiddenArrow((ServerPlayer) ((Object) this), sentQuiverArrow);
    }

    @Inject(
            method = "teleport(Lnet/minecraft/world/level/portal/TeleportTransition;)Lnet/minecraft/server/level/ServerPlayer;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;sendAllPlayerInfo(Lnet/minecraft/server/level/ServerPlayer;)V")
    )
    private void resendQuiverArrow(TeleportTransition transition, CallbackInfoReturnable<ServerPlayer> info) {
        sentQuiverArrow = ItemStack.EMPTY;
    }

    @Inject(method = "getTabListDisplayName", at = @At("RETURN"), cancellable = true)
    private void showAfkInTabList(CallbackInfoReturnable<Component> info) {
        Component name = Afk.tabListName((ServerPlayer) ((Object) this));

        if (name != null) {
            info.setReturnValue(name);
        }
    }

    @Redirect(
            method = "saveEnderPearls",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/throwableitemprojectile/ThrownEnderpearl;save(Lnet/minecraft/world/level/storage/ValueOutput;)Z")
    )
    private boolean markEnderPearl(ThrownEnderpearl enderPearl, ValueOutput output) {
        output.putBoolean(STAYS_IN_WORLD_TAG, true);

        return enderPearl.save(output);
    }

    @Inject(method = "loadAndSpawnEnderPearl", at = @At("HEAD"), cancellable = true)
    private void loadEnderPearlChunk(ValueInput pearlInput, CallbackInfo info) {
        if (!pearlInput.getBooleanOr(STAYS_IN_WORLD_TAG, false)) return;

        info.cancel();

        ServerPlayer self = (ServerPlayer) ((Object) this);
        ServerLevel level = pearlInput.read(ServerPlayer.ENDER_PEARL_DIMENSION_TAG, Level.RESOURCE_KEY_CODEC)
                .map(self.level().getServer()::getLevel)
                .orElse(null);

        if (level == null) return;

        pearlInput.read(Entity.TAG_POS, Vec3.CODEC)
                .map(BlockPos::containing)
                .map(ChunkPos::containing)
                .ifPresent(chunk -> ServerPlayer.placeEnderPearlTicket(level, chunk));
    }
}
