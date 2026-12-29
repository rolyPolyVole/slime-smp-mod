package dev.rolypolyvole.slimesmp.mixin.message;

import net.minecraft.server.commands.MsgCommand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MsgCommand.class)
public abstract class MsgCommandMixin {

    @Inject(method = "register", at = @At("HEAD"), cancellable = true)
    private static void removeVanillaCommand(CallbackInfo info) {
        info.cancel();
    }
}
