package com.github.quiltservertools.ledger.mixin.entities;

import com.github.quiltservertools.ledger.callbacks.EntityLeashCallback;
import com.github.quiltservertools.ledger.utility.LeashTracker;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LeashFenceKnotEntity.class)
public abstract class LeashFenceKnotEntityMixin {
    // Clicking a knot either ties the mobs the player is leading to it or hands the tied mobs over
    // to the player
    @WrapOperation(method = "interact", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Leashable;setLeashedTo(Lnet/minecraft/world/entity/Entity;Z)V"))
    private void ledgerLogLeash(Leashable leashable, Entity holder, boolean synchronize, Operation<Void> original, Player player, InteractionHand hand, Vec3 location) {
        Entity before = leashable.getLeashHolder();
        original.call(leashable, holder, synchronize);
        LeashTracker.logHolderChange(leashable, before, player);
    }

    // The knot was broken (by a player, or because its fence is gone). The tied mobs only drop their
    // leads on their next tick, so log them here while they still point at this knot.
    @Inject(method = "dropItem", at = @At("HEAD"))
    private void ledgerLogKnotBroken(ServerLevel world, Entity breaker, CallbackInfo ci) {
        LeashFenceKnotEntity knot = (LeashFenceKnotEntity) (Object) this;
        for (Leashable leashable : Leashable.leashableLeashedTo(knot)) {
            EntityLeashCallback.EVENT.invoker().leash(
                    (Entity) leashable,
                    knot,
                    knot.getPos(),
                    false,
                    breaker instanceof Player player ? player : null
            );
        }
    }
}
