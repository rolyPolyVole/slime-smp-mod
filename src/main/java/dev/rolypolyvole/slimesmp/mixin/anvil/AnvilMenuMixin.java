package dev.rolypolyvole.slimesmp.mixin.anvil;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.rolypolyvole.slimesmp.mechanics.AnvilNames;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {

    @WrapOperation(
            method = {"createResult", "setItemName"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;")
    )
    private MutableComponent formatName(String text, Operation<MutableComponent> original) {
        return AnvilNames.format(text);
    }

    @Inject(method = "createResult", at = @At("RETURN"))
    private void resendResult(CallbackInfo info) {
        ((AbstractContainerMenu) ((Object) this)).setRemoteSlot(AnvilMenu.RESULT_SLOT, ItemStack.EMPTY);
    }
}
