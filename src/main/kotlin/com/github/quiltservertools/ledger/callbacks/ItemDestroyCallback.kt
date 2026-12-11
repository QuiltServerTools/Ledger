package com.github.quiltservertools.ledger.callbacks

import net.fabricmc.fabric.api.event.Event
import net.fabricmc.fabric.api.event.EventFactory
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.item.ItemEntity

fun interface ItemDestroyCallback {
    fun destroy(entity: ItemEntity, source: DamageSource)

    companion object {
        @JvmField
        val EVENT: Event<ItemDestroyCallback> = EventFactory.createArrayBacked(
            ItemDestroyCallback::class.java,
        ) { listeners ->
            ItemDestroyCallback { entity, source ->
                for (listener in listeners) {
                    listener.destroy(entity, source)
                }
            }
        }
    }
}
