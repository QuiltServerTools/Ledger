package com.github.quiltservertools.ledger.mixin.entities;

import com.github.quiltservertools.ledger.callbacks.PlayerHitCallback;
import com.github.quiltservertools.ledger.callbacks.TotemPopCallback;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.github.quiltservertools.ledger.callbacks.EntityDismountCallback;
import com.github.quiltservertools.ledger.callbacks.EntityKillCallback;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "hurtServer", at = @At("HEAD"))
    private void ledgerStoreHealthBeforeHit(ServerLevel world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir, @Share("healthBeforeHit") LocalFloatRef healthBefore) {
        LivingEntity entity = (LivingEntity) (Object) this;
        healthBefore.set(entity.getHealth() + entity.getAbsorptionAmount());
    }

    // Player vs player hits only, logged with the health (and absorption) actually lost, so armor,
    // enchantments and resistance are already accounted for
    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void ledgerLogPlayerHit(ServerLevel world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir, @Share("healthBeforeHit") LocalFloatRef healthBefore) {
        if (!cir.getReturnValueZ()) return;
        if (!((Object) this instanceof Player victim)) return;
        if (!(source.getEntity() instanceof Player attacker) || attacker == victim) return;

        float damage = Math.max(0, healthBefore.get() - (victim.getHealth() + victim.getAbsorptionAmount()));
        PlayerHitCallback.EVENT.invoker().hit(victim, attacker, source, damage);
    }

    @Inject(method = "checkTotemDeathProtection", at = @At("RETURN"))
    private void ledgerLogTotemPop(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && (Object) this instanceof Player victim && !victim.level().isClientSide()) {
            TotemPopCallback.EVENT.invoker().pop(victim, source);
        }
    }

    @Inject(
            method = "die",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/DamageSource;getEntity()Lnet/minecraft/world/entity/Entity;")
    )
    private void ledgerEntityKillInvoker(DamageSource source, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;

        EntityKillCallback.EVENT.invoker().kill(
                entity.level(), entity.blockPosition(), entity, source
        );
    }

    @Inject(method = "dismountVehicle", at = @At("RETURN"))
    private void onEntityDismount(Entity vehicle, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;

        if (!(entity instanceof Player player)) {
            return;
        }

        EntityDismountCallback.EVENT.invoker().dismount(vehicle, player);
    }
}
