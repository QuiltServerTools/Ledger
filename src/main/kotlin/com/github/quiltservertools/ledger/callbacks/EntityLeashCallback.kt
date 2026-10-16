package com.github.quiltservertools.ledger.callbacks

import net.fabricmc.fabric.api.event.Event
import net.fabricmc.fabric.api.event.EventFactory
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player

fun interface EntityLeashCallback {
    /**
     * [entity] was tied to ([attached]) or untied from the fence at [fencePos]. [player] is null when
     * no player caused it, e.g. when the fence was removed.
     */
    fun leash(entity: Entity, fencePos: BlockPos, attached: Boolean, player: Player?)

    companion object {
        @JvmField
        val EVENT: Event<EntityLeashCallback> = EventFactory.createArrayBacked(
            EntityLeashCallback::class.java,
        ) { listeners ->
            EntityLeashCallback { entity, fencePos, attached, player ->
                for (listener in listeners) {
                    listener.leash(entity, fencePos, attached, player)
                }
            }
        }
    }
}
