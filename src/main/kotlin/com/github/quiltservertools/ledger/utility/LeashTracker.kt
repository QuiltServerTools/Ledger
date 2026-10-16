package com.github.quiltservertools.ledger.utility

import com.github.quiltservertools.ledger.callbacks.EntityLeashCallback
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.Leashable
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity
import net.minecraft.world.entity.player.Player

object LeashTracker {
    /**
     * Compares the leash holder before and after a leash change made on behalf of [player] and
     * reports the entity as tied to or untied from a fence when either side is a fence knot.
     */
    @JvmStatic
    fun logHolderChange(leashable: Leashable, before: Entity?, player: Player?) {
        val entity = leashable as? Entity ?: return
        if (entity.level().isClientSide) return

        val after = leashable.leashHolder
        if (after === before) return

        if (before is LeashFenceKnotEntity) {
            EntityLeashCallback.EVENT.invoker().leash(entity, before.pos, false, player)
        }
        if (after is LeashFenceKnotEntity) {
            EntityLeashCallback.EVENT.invoker().leash(entity, after.pos, true, player)
        }
    }
}
