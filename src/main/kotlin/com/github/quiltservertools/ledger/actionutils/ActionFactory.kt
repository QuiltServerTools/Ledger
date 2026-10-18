package com.github.quiltservertools.ledger.actionutils

import com.github.quiltservertools.ledger.actions.ActionType
import com.github.quiltservertools.ledger.actions.BlockBreakActionType
import com.github.quiltservertools.ledger.actions.BlockChangeActionType
import com.github.quiltservertools.ledger.actions.BlockPlaceActionType
import com.github.quiltservertools.ledger.actions.EntityChangeActionType
import com.github.quiltservertools.ledger.actions.EntityDismountActionType
import com.github.quiltservertools.ledger.actions.EntityKillActionType
import com.github.quiltservertools.ledger.actions.EntityLeashActionType
import com.github.quiltservertools.ledger.actions.EntityMountActionType
import com.github.quiltservertools.ledger.actions.EntityUnleashActionType
import com.github.quiltservertools.ledger.actions.ItemBreakActionType
import com.github.quiltservertools.ledger.actions.ItemDespawnActionType
import com.github.quiltservertools.ledger.actions.ItemDestroyActionType
import com.github.quiltservertools.ledger.actions.ItemDropActionType
import com.github.quiltservertools.ledger.actions.ItemInsertActionType
import com.github.quiltservertools.ledger.actions.ItemModifyActionType
import com.github.quiltservertools.ledger.actions.ItemPickUpActionType
import com.github.quiltservertools.ledger.actions.ItemRemoveActionType
import com.github.quiltservertools.ledger.actions.PlayerHitActionType
import com.github.quiltservertools.ledger.actions.PlayerTargetActionType
import com.github.quiltservertools.ledger.actions.TotemPopActionType
import com.github.quiltservertools.ledger.utility.NbtUtils
import com.github.quiltservertools.ledger.utility.NbtUtils.createNbt
import com.github.quiltservertools.ledger.utility.Sources
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.animal.golem.CopperGolem
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState

object ActionFactory {
    fun blockBreakAction(
        world: Level,
        pos: BlockPos,
        state: BlockState,
        source: String,
        entity: BlockEntity? = null,
    ): BlockBreakActionType {
        val action = BlockBreakActionType()
        setBlockData(action, pos, world, Blocks.AIR.defaultBlockState(), state, source, entity)

        return action
    }

    fun blockBreakAction(
        world: Level,
        pos: BlockPos,
        state: BlockState,
        player: Player,
        entity: BlockEntity? = null,
        source: String = Sources.PLAYER,
    ): BlockChangeActionType {
        val action = blockBreakAction(world, pos, state, source, entity)
        action.sourceProfile = player.nameAndId()

        return action
    }

    fun blockPlaceAction(
        world: Level,
        pos: BlockPos,
        state: BlockState,
        source: String,
        entity: BlockEntity? = null,
    ): BlockChangeActionType {
        val action = BlockPlaceActionType()
        setBlockData(action, pos, world, state, Blocks.AIR.defaultBlockState(), source, entity)

        return action
    }

    fun blockPlaceAction(
        world: Level,
        pos: BlockPos,
        state: BlockState,
        player: Player,
        entity: BlockEntity? = null,
        source: String = Sources.PLAYER,
    ): BlockChangeActionType {
        val action = blockPlaceAction(world, pos, state, source, entity)
        action.sourceProfile = player.nameAndId()

        return action
    }

    private fun setBlockData(
        action: ActionType,
        pos: BlockPos,
        world: Level,
        state: BlockState,
        oldState: BlockState,
        source: String,
        entity: BlockEntity? = null,
    ) {
        action.pos = pos
        action.world = world.dimension().identifier()
        action.objectIdentifier = BuiltInRegistries.BLOCK.getKey(state.block)
        action.oldObjectIdentifier = BuiltInRegistries.BLOCK.getKey(oldState.block)
        action.objectState = NbtUtils.blockStateToProperties(state)?.toString()
        action.oldObjectState = NbtUtils.blockStateToProperties(oldState)?.toString()
        action.sourceName = source
        action.extraData = entity?.saveWithoutMetadata(world.registryAccess())?.toString()
    }

    fun itemInsertAction(world: Level, stack: ItemStack, pos: BlockPos, source: String): ItemInsertActionType {
        val action = ItemInsertActionType()
        setItemData(action, pos, world, stack, source)

        return action
    }

    fun itemInsertAction(world: Level, stack: ItemStack, pos: BlockPos, source: LivingEntity): ItemInsertActionType {
        val action = ItemInsertActionType()
        var sourceType = Sources.UNKNOWN
        if (source is Player) {
            sourceType = Sources.PLAYER
            action.sourceProfile = source.nameAndId()
        } else if (source is CopperGolem) {
            sourceType = Sources.COPPER_GOLEM
            action.sourceName = sourceType
        }
        setItemData(action, pos, world, stack, sourceType)

        return action
    }

    fun itemRemoveAction(world: Level, stack: ItemStack, pos: BlockPos, source: String): ItemRemoveActionType {
        val action = ItemRemoveActionType()
        setItemData(action, pos, world, stack, source)

        return action
    }

    fun itemRemoveAction(world: Level, stack: ItemStack, pos: BlockPos, source: LivingEntity): ItemRemoveActionType {
        val action = ItemRemoveActionType()
        var sourceType = Sources.UNKNOWN
        if (source is Player) {
            sourceType = Sources.PLAYER
            action.sourceProfile = source.nameAndId()
        } else if (source is CopperGolem) {
            sourceType = Sources.COPPER_GOLEM
            action.sourceName = sourceType
        }
        setItemData(action, pos, world, stack, sourceType)

        return action
    }

    fun itemPickUpAction(entity: ItemEntity, source: Player): ItemPickUpActionType {
        val action = ItemPickUpActionType()

        setItemData(action, entity.blockPosition(), entity.level(), entity.item, Sources.PLAYER)

        action.oldObjectState = entity.createNbt().toString()
        action.sourceProfile = source.nameAndId()

        return action
    }

    fun itemDespawnAction(entity: ItemEntity): ItemDespawnActionType {
        val action = ItemDespawnActionType()

        setItemData(action, entity.blockPosition(), entity.level(), entity.item, Sources.DESPAWN)

        action.oldObjectState = entity.createNbt().toString()

        return action
    }

    fun itemDestroyAction(entity: ItemEntity, cause: DamageSource): ItemDestroyActionType {
        val action = ItemDestroyActionType()
        val destroyer = cause.entity

        val source = when (destroyer) {
            is Player -> Sources.PLAYER
            null -> cause.msgId
            else -> BuiltInRegistries.ENTITY_TYPE.getKey(destroyer.type).path
        }
        setItemData(action, entity.blockPosition(), entity.level(), entity.item, source)

        action.oldObjectState = entity.createNbt().toString()
        if (destroyer is Player) action.sourceProfile = destroyer.nameAndId()

        return action
    }

    fun itemBreakAction(stack: ItemStack, player: Player): ItemBreakActionType {
        val action = ItemBreakActionType()

        // Logged with one durability left, so a rollback hands back a usable item instead of one
        // that breaks again on its next use
        val restoredStack = stack.copy().apply { damageValue = maxDamage - 1 }
        val entity = ItemEntity(player.level(), player.x, player.y, player.z, restoredStack)

        setItemData(action, player.blockPosition(), player.level(), restoredStack, Sources.PLAYER)

        action.oldObjectState = entity.createNbt().toString()
        action.sourceProfile = player.nameAndId()

        return action
    }

    fun itemModifyAction(
        player: Player,
        pos: BlockPos,
        oldStack: ItemStack,
        newStack: ItemStack,
    ): ItemModifyActionType {
        val action = ItemModifyActionType()

        setItemData(action, pos, player.level(), newStack, Sources.PLAYER)
        action.oldObjectIdentifier = BuiltInRegistries.ITEM.getKey(oldStack.item)

        action.oldObjectState = oldStack.createNbt(player.level().registryAccess()).toString()
        action.sourceProfile = player.nameAndId()

        return action
    }

    fun itemDropAction(entity: ItemEntity, source: LivingEntity): ItemDropActionType {
        val action = ItemDropActionType()

        setItemData(action, entity.blockPosition(), entity.level(), entity.item, Sources.PLAYER)

        action.objectState = entity.createNbt().toString()
        if (source is Player) {
            action.sourceProfile = source.nameAndId()
        } else if (source is CopperGolem) {
            action.sourceName = Sources.COPPER_GOLEM
        }

        return action
    }

    fun blockChangeAction(
        world: Level,
        pos: BlockPos,
        oldState: BlockState,
        newState: BlockState,
        oldBlockEntity: BlockEntity?,
        source: String,
        player: Player?,
    ): ActionType {
        val action = BlockChangeActionType()
        setBlockData(action, pos, world, newState, oldState, source, oldBlockEntity)
        action.sourceProfile = player?.nameAndId()
        return action
    }

    private fun setItemData(action: ActionType, pos: BlockPos, world: Level, stack: ItemStack, source: String) {
        action.pos = pos
        action.world = world.dimension().identifier()
        action.objectIdentifier = BuiltInRegistries.ITEM.getKey(stack.item)
        action.sourceName = source
        if (!stack.isEmpty) {
            action.extraData = stack.createNbt(world.registryAccess()).toString()
        }
    }

    fun entityKillAction(world: Level, pos: BlockPos, entity: Entity, cause: DamageSource): EntityKillActionType {
        val killer = cause.entity
        val action = EntityKillActionType()

        when {
            killer is Player -> {
                setEntityData(action, pos, world, entity, Sources.PLAYER)
                action.sourceProfile = killer.nameAndId()
            }

            killer != null -> {
                val source = BuiltInRegistries.ENTITY_TYPE.getKey(killer.type).path
                setEntityData(action, pos, world, entity, source)
            }

            else -> {
                setEntityData(action, pos, world, entity, cause.msgId)
            }
        }

        return action
    }

    fun entityKillAction(world: Level, pos: BlockPos, entity: Entity, source: String): EntityKillActionType {
        val action = EntityKillActionType()
        setEntityData(action, pos, world, entity, source)
        return action
    }

    private fun setEntityData(action: ActionType, pos: BlockPos, world: Level, entity: Entity, source: String) {
        action.pos = pos
        action.world = world.dimension().identifier()
        action.objectIdentifier = BuiltInRegistries.ENTITY_TYPE.getKey(entity.type)
        action.sourceName = source
        action.extraData = entity.createNbt().toString()
    }

    fun entityChangeAction(
        world: Level,
        pos: BlockPos,
        oldEntityTags: CompoundTag,
        entity: Entity,
        itemStack: ItemStack?,
        entityActor: Entity?,
        sourceType: String,
    ): EntityChangeActionType {
        val action = EntityChangeActionType()

        action.pos = pos
        action.world = world.dimension().identifier()
        action.objectIdentifier = BuiltInRegistries.ENTITY_TYPE.getKey(entity.type)
        action.oldObjectIdentifier = BuiltInRegistries.ENTITY_TYPE.getKey(entity.type)

        if (itemStack != null && !itemStack.isEmpty) {
            action.extraData = itemStack.createNbt(world.registryAccess()).toString()
        }
        action.oldObjectState = oldEntityTags.toString()
        action.objectState = entity.createNbt().toString()
        action.sourceName = sourceType

        if (entityActor is Player) {
            action.sourceProfile = entityActor.nameAndId()
        }

        return action
    }

    fun entityLeashAction(
        entity: Entity,
        holder: Entity,
        pos: BlockPos,
        attached: Boolean,
        player: Player?,
    ): ActionType {
        val action = if (attached) EntityLeashActionType() else EntityUnleashActionType()

        action.pos = pos
        action.world = entity.level().dimension().identifier()
        action.objectIdentifier = BuiltInRegistries.ENTITY_TYPE.getKey(entity.type)
        action.oldObjectIdentifier = action.objectIdentifier
        action.objectState = entity.createNbt().toString()
        if (holder !is LeashFenceKnotEntity) {
            action.extraData = BuiltInRegistries.ENTITY_TYPE.getKey(holder.type).toString()
        }

        if (player != null) {
            action.sourceName = Sources.PLAYER
            action.sourceProfile = player.nameAndId()
        } else {
            action.sourceName = Sources.BROKE
        }

        return action
    }

    fun playerHitAction(victim: Player, attacker: Player, cause: DamageSource, damage: Float): PlayerHitActionType {
        val action = PlayerHitActionType()
        val data = setPlayerTargetData(action, victim, cause)
        data.putFloat(PlayerTargetActionType.DAMAGE, damage)
        action.extraData = data.toString()
        return action
    }

    fun totemPopAction(victim: Player, cause: DamageSource): TotemPopActionType {
        val action = TotemPopActionType()
        action.extraData = setPlayerTargetData(action, victim, cause).toString()
        return action
    }

    /**
     * Source and victim of a [PlayerTargetActionType]. The source follows entity-kill: the attacking
     * player, else the attacking entity's type, else the damage type (fall, lava, ...). Returns the
     * victim data for extraData, so callers can add to it before storing it.
     */
    private fun setPlayerTargetData(action: PlayerTargetActionType, victim: Player, cause: DamageSource): CompoundTag {
        action.pos = victim.blockPosition()
        action.world = victim.level().dimension().identifier()
        action.objectIdentifier = BuiltInRegistries.ENTITY_TYPE.getKey(victim.type)
        action.oldObjectIdentifier = action.objectIdentifier

        val attacker = cause.entity
        when {
            attacker is Player -> {
                action.sourceName = Sources.PLAYER
                action.sourceProfile = attacker.nameAndId()
            }

            attacker != null -> action.sourceName = BuiltInRegistries.ENTITY_TYPE.getKey(attacker.type).path

            else -> action.sourceName = cause.msgId
        }

        val profile = victim.nameAndId()
        val data = PlayerTargetActionType.victimData(profile.name(), profile.id().toString())

        val weapon = cause.weaponItem
        if (weapon != null && !weapon.isEmpty) {
            data.putString(PlayerTargetActionType.WEAPON, weapon.hoverName.string)
        }

        val direct = cause.directEntity
        if (direct != null && direct !== attacker) {
            data.putString(
                PlayerTargetActionType.PROJECTILE,
                BuiltInRegistries.ENTITY_TYPE.getKey(direct.type).toString(),
            )
        }

        return data
    }

    fun entityMountAction(entity: Entity, player: Player): EntityMountActionType {
        val world = entity.level()

        val action = EntityMountActionType()

        action.pos = entity.blockPosition()
        action.world = world.dimension().identifier()
        action.objectIdentifier = BuiltInRegistries.ENTITY_TYPE.getKey(entity.type)
        action.oldObjectIdentifier = BuiltInRegistries.ENTITY_TYPE.getKey(entity.type)

        action.objectState = entity.createNbt().toString()
        action.sourceName = Sources.PLAYER

        action.sourceProfile = player.nameAndId()

        return action
    }

    fun entityDismountAction(entity: Entity, player: Player): EntityDismountActionType {
        val world = entity.level()

        val action = EntityDismountActionType()

        action.pos = entity.blockPosition()
        action.world = world.dimension().identifier()
        action.objectIdentifier = BuiltInRegistries.ENTITY_TYPE.getKey(entity.type)
        action.oldObjectIdentifier = BuiltInRegistries.ENTITY_TYPE.getKey(entity.type)

        action.objectState = entity.createNbt().toString()
        action.sourceName = Sources.PLAYER

        action.sourceProfile = player.nameAndId()

        return action
    }
}
