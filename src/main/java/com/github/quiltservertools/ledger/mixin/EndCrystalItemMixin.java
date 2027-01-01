package com.github.quiltservertools.ledger.mixin;

import com.github.quiltservertools.ledger.callbacks.EntityPlaceCallback;
import com.github.quiltservertools.ledger.utility.Sources;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EndCrystalItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EndCrystalItem.class)
public abstract class EndCrystalItemMixin {
    @WrapOperation(
            method = "useOn",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"
            )
    )
    private boolean ledgerEndCrystalPlaceCallback(
            Level world,
            Entity entity,
            Operation<Boolean> original,
            @Local(argsOnly = true) UseOnContext context
    ) {
        boolean added = original.call(world, entity);
        if (added) {
            Player player = context.getPlayer();
            EntityPlaceCallback.EVENT.invoker().place(
                    world,
                    entity.blockPosition(),
                    entity,
                    player == null ? Sources.UNKNOWN : Sources.PLAYER,
                    player
            );
        }
        return added;
    }
}
