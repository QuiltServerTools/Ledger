package com.github.quiltservertools.ledger.mixin.entities;

import com.github.quiltservertools.ledger.callbacks.ItemDespawnCallback;
import com.github.quiltservertools.ledger.callbacks.ItemDestroyCallback;
import com.github.quiltservertools.ledger.callbacks.ItemPickUpCallback;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin extends Entity {

    @Shadow
    public abstract ItemStack getItem();

    public ItemEntityMixin(EntityType<?> type, Level world) {
        super(type, world);
    }

    @Inject(method = "playerTouch", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;add(Lnet/minecraft/world/item/ItemStack;)Z"))
    public void storeItemStack(Player player, CallbackInfo ci, @Local ItemStack itemStack, @Share("originalItemStack") LocalRef<ItemStack> originalItemStackRef) {
        originalItemStackRef.set(itemStack.copy());
    }

    // The first discard in tick removes empty stacks, the second one is the despawn at the end of the lifetime
    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;discard()V", ordinal = 1))
    private void logItemDespawn(CallbackInfo ci) {
        ItemDespawnCallback.EVENT.invoker().despawn((ItemEntity) (Object) this);
    }

    // Fire, lava, cactus, explosions and the like. Container items have already dropped their contents at this point
    @Inject(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;discard()V"))
    private void logItemDestroy(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        ItemDestroyCallback.EVENT.invoker().destroy((ItemEntity) (Object) this, source);
    }

    // Falling into the void. ItemEntity doesn't override onBelowWorld, so this adds the override.
    @Override
    protected void onBelowWorld() {
        if (this.level() instanceof ServerLevel level) {
            ItemDestroyCallback.EVENT.invoker().destroy((ItemEntity) (Object) this, level.damageSources().fellOutOfWorld());
        }
        super.onBelowWorld();
    }

    // insertStack modifies the ItemStack instance of the ItemEntity
    // The player may not be able to pick up all items from the stack
    @Inject(method = "playerTouch", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;add(Lnet/minecraft/world/item/ItemStack;)Z", shift = At.Shift.AFTER))
    private void logPlayerItemPickUp(Player player, CallbackInfo ci, @Local ItemStack modifiedItemStack, @Share("originalItemStack") LocalRef<ItemStack> originalItemStackRef) {
        var originalItemStack = originalItemStackRef.get();

        int modifiedCount = modifiedItemStack.getCount();
        int originalCount = originalItemStack.getCount();
        if (modifiedCount < originalCount) {
            ItemEntity itemEntityCopy = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), originalItemStackRef.get().copyWithCount(originalCount - modifiedCount));
            ItemPickUpCallback.EVENT.invoker().pickUp(itemEntityCopy, player);
        }
    }
}
