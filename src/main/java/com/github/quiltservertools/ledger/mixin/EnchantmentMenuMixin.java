package com.github.quiltservertools.ledger.mixin;

import com.github.quiltservertools.ledger.callbacks.ItemModifyCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin {
    @Shadow
    @Final
    private Container enchantSlots;

    @Unique
    private ItemStack ledgerOriginalStack = ItemStack.EMPTY;

    // The item is enchanted in place, so keep a copy of it before the enchantments are applied
    @Inject(method = "lambda$clickMenuButton$0", at = @At("HEAD"))
    private void ledgerStoreOriginal(ItemStack stack, int buttonId, Player player, int cost, ItemStack lapis, Level world, BlockPos pos, CallbackInfo ci) {
        ledgerOriginalStack = stack.copy();
    }

    // Only reached when the item was actually enchanted
    @Inject(
            method = "lambda$clickMenuButton$0",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Container;setChanged()V")
    )
    private void ledgerLogItemModify(ItemStack stack, int buttonId, Player player, int cost, ItemStack lapis, Level world, BlockPos pos, CallbackInfo ci) {
        if (player instanceof ServerPlayer) {
            ItemModifyCallback.EVENT.invoker().modify(player, pos, ledgerOriginalStack, enchantSlots.getItem(0).copy());
        }
        ledgerOriginalStack = ItemStack.EMPTY;
    }
}
