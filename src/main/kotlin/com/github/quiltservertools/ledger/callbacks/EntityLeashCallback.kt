package com.github.quiltservertools.ledger.callbacks

import net.fabricmc.fabric.api.event.Event
import net.fabricmc.fabric.api.event.EventFactory
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player

fun interface EntityLeashCallback {
    /**
     * [entity] was tied to ([attached]) or untied from [holder], a fence knot or another entity such as
     * a happy ghast. [pos] is the fence position or the holder's position. [player] is null when no
     * player caused it, e.g. when the fence was removed.
     */
    fun leash(entity: Entity, holder: Entity, pos: BlockPos, attached: Boolean, player: Player?)

    companion object {
        @JvmField
        val EVENT: Event<EntityLeashCallback> = EventFactory.createArrayBacked(
            EntityLeashCallback::class.java,
        ) { listeners ->
            EntityLeashCallback { entity, holder, pos, attached, player ->
                for (listener in listeners) {
                    listener.leash(entity, holder, pos, attached, player)
                }
            }
        }
    }
}
