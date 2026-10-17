package com.github.quiltservertools.ledger.callbacks

import net.fabricmc.fabric.api.event.Event
import net.fabricmc.fabric.api.event.EventFactory
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.player.Player

fun interface TotemPopCallback {
    /** A totem of undying saved [victim] from the damage described by [source]. */
    fun pop(victim: Player, source: DamageSource)

    companion object {
        @JvmField
        val EVENT: Event<TotemPopCallback> = EventFactory.createArrayBacked(
            TotemPopCallback::class.java,
        ) { listeners ->
            TotemPopCallback { victim, source ->
                for (listener in listeners) {
                    listener.pop(victim, source)
                }
            }
        }
    }
}
