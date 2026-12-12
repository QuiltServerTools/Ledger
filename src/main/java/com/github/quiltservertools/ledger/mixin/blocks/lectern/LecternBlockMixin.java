package com.github.quiltservertools.ledger.mixin.blocks.lectern;

import com.github.quiltservertools.ledger.callbacks.ItemInsertCallback;
import com.github.quiltservertools.ledger.utility.PlayerLecternHook;
import com.github.quiltservertools.ledger.utility.Sources;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LecternBlock.class)
public class LecternBlockMixin {
    @Inject(method = "placeBook", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/LecternBlock;resetBookState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)V", shift = At.Shift.AFTER))
    private static void logPutBook(LivingEntity user, Level world, BlockPos pos, BlockState state, ItemStack stack, CallbackInfo ci) {
        if (world instanceof ServerLevel serverLevel && user instanceof ServerPlayer player
                && world.getBlockEntity(pos) instanceof LecternBlockEntity lectern) {
            ItemInsertCallback.EVENT.invoker().insert(lectern.getBook(), pos, serverLevel, Sources.PLAYER, player);
        }
    }

    @Inject(method = "openScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;openMenu(Lnet/minecraft/world/MenuProvider;)Ljava/util/OptionalInt;"))
    public void storeLectern(Level world, BlockPos pos, Player player, CallbackInfo ci) {
        PlayerLecternHook.getActiveHandlers().put(player, world.getBlockEntity(pos));
    }
}
