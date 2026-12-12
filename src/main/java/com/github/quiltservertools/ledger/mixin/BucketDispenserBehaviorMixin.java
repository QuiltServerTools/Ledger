package com.github.quiltservertools.ledger.mixin;

import com.github.quiltservertools.ledger.callbacks.BlockBreakCallback;
import com.github.quiltservertools.ledger.callbacks.BlockChangeCallback;
import com.github.quiltservertools.ledger.utility.Sources;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.FillBucketDispenseBehavior;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FillBucketDispenseBehavior.class)
public abstract class BucketDispenserBehaviorMixin {

    @WrapOperation(
            method = "execute",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/BucketPickup;pickupBlock(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/item/ItemStack;"
            )
    )
    private ItemStack logFluidPickup(BucketPickup pickup, LivingEntity user, LevelAccessor level, BlockPos pos,
                                    BlockState before, Operation<ItemStack> original, @Local(argsOnly = true) BlockSource source) {
        var world = source.level();
        var beforeEntity = world.getBlockEntity(pos);
        ItemStack result = original.call(pickup, user, level, pos, before);
        if (result.isEmpty()) {
            return result;
        }

        BlockState after = world.getBlockState(pos);
        if (after.isAir()) {
            BlockBreakCallback.EVENT.invoker().breakBlock(world, pos, before, beforeEntity, Sources.REDSTONE);
        } else if (before != after) {
            BlockChangeCallback.EVENT.invoker().changeBlock(
                    world, pos, before, after, beforeEntity, world.getBlockEntity(pos), Sources.REDSTONE
            );
        }
        return result;
    }
}
