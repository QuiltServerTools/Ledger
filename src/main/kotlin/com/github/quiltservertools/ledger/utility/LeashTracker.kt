package com.github.quiltservertools.ledger.utility

import com.github.quiltservertools.ledger.callbacks.EntityLeashCallback
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.Leashable
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity
import net.minecraft.world.entity.player.Player

object LeashTracker {
    /**
     * Compares the leash holder before and after a leash change made on behalf of [player] and
     * reports the entity as tied to or untied from a fence knot or another entity (e.g. a happy ghast).
     * A player holding the lead is only leading the entity and is not logged.
     */
    @JvmStatic
    fun logHolderChange(leashable: Leashable, before: Entity?, player: Player?) {
        val entity = leashable as? Entity ?: return
        if (entity.level().isClientSide) return

        val after = leashable.leashHolder
        if (after === before) return

        if (before != null && before !is Player) {
            EntityLeashCallback.EVENT.invoker().leash(entity, before, holderPos(before), false, player)
        }
        if (after != null && after !is Player) {
            EntityLeashCallback.EVENT.invoker().leash(entity, after, holderPos(after), true, player)
        }
    }

    @JvmStatic
    fun holderPos(holder: Entity): BlockPos = if (holder is LeashFenceKnotEntity) holder.pos else holder.blockPosition()
}
