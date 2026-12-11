package com.github.quiltservertools.ledger.mixin;

import com.github.quiltservertools.ledger.callbacks.ItemModifyCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// The loom's result slot is an anonymous class
@Mixin(targets = "net.minecraft.world.inventory.LoomMenu$6")
public abstract class LoomResultSlotMixin {
    @Shadow
    @Final
    LoomMenu this$0;

    @Shadow
    @Final
    ContainerLevelAccess val$access;

    // Runs before the banner is taken out of its input slot
    @Inject(method = "onTake", at = @At("HEAD"))
    private void ledgerLogItemModify(Player player, ItemStack result, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer)) {
            return;
        }

        ItemStack original = this$0.getBannerSlot().getItem().copyWithCount(result.getCount());
        BlockPos pos = val$access.evaluate((world, blockPos) -> blockPos, player.blockPosition());
        ItemModifyCallback.EVENT.invoker().modify(player, pos, original, result.copy());
    }
}
