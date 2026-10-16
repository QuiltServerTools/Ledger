package com.github.quiltservertools.ledger.mixin.entities;

import com.github.quiltservertools.ledger.utility.LeashTracker;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Player interactions with a leashed entity or a fence knot that move leads around: taking a mob
 * off a fence by using a lead on it, and cutting leads with shears.
 */
@Mixin(Entity.class)
public abstract class EntityLeashMixin {
    @WrapOperation(method = "interact", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Leashable;setLeashedTo(Lnet/minecraft/world/entity/Entity;Z)V"))
    private void ledgerLogLeash(Leashable leashable, Entity holder, boolean synchronize, Operation<Void> original, Player player, InteractionHand hand, Vec3 location) {
        Entity before = leashable.getLeashHolder();
        original.call(leashable, holder, synchronize);
        LeashTracker.logHolderChange(leashable, before, player);
    }

    @WrapOperation(method = "interact", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Leashable;dropLeash()V"))
    private void ledgerLogDropLeash(Leashable leashable, Operation<Void> original, Player player, InteractionHand hand, Vec3 location) {
        Entity before = leashable.getLeashHolder();
        original.call(leashable);
        LeashTracker.logHolderChange(leashable, before, player);
    }

    @WrapOperation(method = "interact", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Leashable;removeLeash()V"))
    private void ledgerLogRemoveLeash(Leashable leashable, Operation<Void> original, Player player, InteractionHand hand, Vec3 location) {
        Entity before = leashable.getLeashHolder();
        original.call(leashable);
        LeashTracker.logHolderChange(leashable, before, player);
    }

    @WrapOperation(method = "dropAllLeashConnections", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Leashable;dropLeash()V"))
    private void ledgerLogShearLeash(Leashable leashable, Operation<Void> original, Player player) {
        Entity before = leashable.getLeashHolder();
        original.call(leashable);
        LeashTracker.logHolderChange(leashable, before, player);
    }
}
