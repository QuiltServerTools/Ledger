package com.github.quiltservertools.ledger.callbacks

import net.fabricmc.fabric.api.event.Event
import net.fabricmc.fabric.api.event.EventFactory
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack

/**
 * A player modified an item at a workstation (anvil, enchanting table, smithing table, grindstone, loom).
 * pos is the position of the workstation.
 */
fun interface ItemModifyCallback {
    fun modify(player: Player, pos: BlockPos, oldStack: ItemStack, newStack: ItemStack)

    companion object {
        @JvmField
        val EVENT: Event<ItemModifyCallback> = EventFactory.createArrayBacked(
            ItemModifyCallback::class.java,
        ) { listeners ->
            ItemModifyCallback { player, pos, oldStack, newStack ->
                for (listener in listeners) {
                    listener.modify(player, pos, oldStack, newStack)
                }
            }
        }
    }
}
