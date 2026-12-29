package dev.rolypolyvole.slimesmp.mixin.anvil;

import net.minecraft.network.protocol.game.ServerboundRenameItemPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {

    @Shadow
    public ServerPlayer player;

    @Inject(method = "handleRenameItem", at = @At("HEAD"))
    private void previewNameBeforeNextTick(ServerboundRenameItemPacket packet, CallbackInfo info) {
        MinecraftServer server = player.level().getServer();

        if (!server.isSameThread()) {
            server.execute(() -> previewName(packet.getName()));
        }
    }

    @Unique
    private void previewName(String name) {
        if (player.containerMenu instanceof AnvilMenu menu && menu.stillValid(player) && menu.setItemName(name)) {
            menu.broadcastChanges();
        }
    }
}
