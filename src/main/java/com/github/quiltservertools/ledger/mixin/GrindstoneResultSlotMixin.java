package com.github.quiltservertools.ledger.mixin;

import com.github.quiltservertools.ledger.callbacks.ItemModifyCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// The grindstone's result slot is an anonymous class
@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
public abstract class GrindstoneResultSlotMixin {
    @Shadow
    @Final
    GrindstoneMenu this$0;

    @Shadow
    @Final
    ContainerLevelAccess val$access;

    // Runs before the inputs are cleared. With two inputs they are merged, the first one counts as the original.
    @Inject(method = "onTake", at = @At("HEAD"))
    private void ledgerLogItemModify(Player player, ItemStack result, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer)) {
            return;
        }

        ItemStack original = this$0.getSlot(GrindstoneMenu.INPUT_SLOT).getItem();
        if (original.isEmpty()) {
            original = this$0.getSlot(GrindstoneMenu.ADDITIONAL_SLOT).getItem();
        }

        BlockPos pos = val$access.evaluate((world, blockPos) -> blockPos, player.blockPosition());
        ItemModifyCallback.EVENT.invoker().modify(player, pos, original.copy(), result.copy());
    }
}
