package com.github.quiltservertools.ledger.mixin;

import com.github.quiltservertools.ledger.callbacks.ItemModifyCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SmithingMenu.class)
public abstract class SmithingMenuMixin extends ItemCombinerMenu {
    private SmithingMenuMixin(MenuType<?> menuType, int containerId, Inventory inventory, ContainerLevelAccess access, ItemCombinerMenuSlotDefinition itemInputSlots) {
        super(menuType, containerId, inventory, access, itemInputSlots);
    }

    // Runs before the inputs are consumed, so the base slot still holds the item before the upgrade or trim
    @Inject(method = "onTake", at = @At("HEAD"))
    private void ledgerLogItemModify(Player player, ItemStack result, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer)) {
            return;
        }

        ItemStack original = this.inputSlots.getItem(SmithingMenu.BASE_SLOT);
        BlockPos pos = this.access.evaluate((world, blockPos) -> blockPos, player.blockPosition());
        ItemModifyCallback.EVENT.invoker().modify(player, pos, original.copy(), result.copy());
    }
}
