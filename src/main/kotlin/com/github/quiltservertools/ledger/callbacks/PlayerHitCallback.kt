package com.github.quiltservertools.ledger.callbacks

import net.fabricmc.fabric.api.event.Event
import net.fabricmc.fabric.api.event.EventFactory
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.player.Player

fun interface PlayerHitCallback {
    /** [attacker] hit [victim] (both players), taking [damage] health and absorption from them. */
    fun hit(victim: Player, attacker: Player, source: DamageSource, damage: Float)

    companion object {
        @JvmField
        val EVENT: Event<PlayerHitCallback> = EventFactory.createArrayBacked(
            PlayerHitCallback::class.java,
        ) { listeners ->
            PlayerHitCallback { victim, attacker, source, damage ->
                for (listener in listeners) {
                    listener.hit(victim, attacker, source, damage)
                }
            }
        }
    }
}
