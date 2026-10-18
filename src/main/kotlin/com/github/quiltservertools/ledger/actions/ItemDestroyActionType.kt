package com.github.quiltservertools.ledger.actions

import com.github.quiltservertools.ledger.utility.getWorld
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.DoubleTag
import net.minecraft.nbt.ListTag
import net.minecraft.server.MinecraftServer
import net.minecraft.world.level.levelgen.Heightmap

// Rolling back respawns the destroyed item where it was destroyed, restoring removes it again
class ItemDestroyActionType : ItemPickUpActionType() {
    override val identifier = "item-destroy"

    private var voidRespawnPos: DoubleArray? = null

    // The item was logged with no health left and possibly burning, so it would be destroyed again by the next hit
    override fun getRespawnTag(): CompoundTag = super.getRespawnTag().apply {
        putShort("Health", FULL_HEALTH)
        remove("Fire")
        voidRespawnPos?.let { pos ->
            put("Pos", ListTag().apply { pos.forEach { add(DoubleTag.valueOf(it)) } })
            put("Motion", ListTag().apply { repeat(pos.size) { add(DoubleTag.valueOf(0.0)) } })
        }
    }

    // An item that fell into the void would just fall again, so it is put on top of the highest block
    // in its column instead. Without any block there, it can't be rolled back.
    override fun rollback(server: MinecraftServer): Boolean {
        if (sourceName != OUT_OF_WORLD) return super.rollback(server)

        val world = server.getWorld(world) ?: return false
        val top = world.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.x, pos.z)
        if (top <= world.minY) return false

        voidRespawnPos = doubleArrayOf(pos.x + CENTER, top.toDouble(), pos.z + CENTER)
        return super.rollback(server)
    }

    companion object {
        private const val FULL_HEALTH: Short = 5
        private const val OUT_OF_WORLD = "outOfWorld"
        private const val CENTER = 0.5
    }
}
