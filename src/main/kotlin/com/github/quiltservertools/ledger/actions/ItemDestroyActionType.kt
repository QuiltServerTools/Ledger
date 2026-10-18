package com.github.quiltservertools.ledger.actions

import net.minecraft.nbt.CompoundTag

// Rolling back respawns the destroyed item where it was destroyed, restoring removes it again
class ItemDestroyActionType : ItemPickUpActionType() {
    override val identifier = "item-destroy"

    // The item was logged with no health left and possibly burning, so it would be destroyed again by the next hit
    override fun getRespawnTag(): CompoundTag = super.getRespawnTag().apply {
        putShort("Health", FULL_HEALTH)
        remove("Fire")
    }

    companion object {
        private const val FULL_HEALTH: Short = 5
    }
}
