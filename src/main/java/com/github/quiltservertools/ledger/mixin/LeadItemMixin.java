package com.github.quiltservertools.ledger.mixin;

import com.github.quiltservertools.ledger.utility.LeashTracker;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.LeadItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LeadItem.class)
public abstract class LeadItemMixin {
    // Using a lead on a fence ties every mob the player is leading to that fence
    @WrapOperation(method = "bindPlayerMobs", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Leashable;setLeashedTo(Lnet/minecraft/world/entity/Entity;Z)V"))
    private static void ledgerLogLeash(Leashable leashable, Entity holder, boolean synchronize, Operation<Void> original, Player player, Level world, BlockPos pos) {
        Entity before = leashable.getLeashHolder();
        original.call(leashable, holder, synchronize);
        LeashTracker.logHolderChange(leashable, before, player);
    }
}
