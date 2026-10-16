package com.github.quiltservertools.ledger.actions

import net.minecraft.commands.CommandSourceStack
import net.minecraft.network.chat.Component

/**
 * An entity was tied to a fence with a lead. Only recorded, without rollback or restore: the entity
 * and the lead may have moved anywhere since.
 */
class EntityLeashActionType : AbstractActionType() {
    override val identifier = "entity-leash"

    override fun getTranslationType() = "entity"

    override fun getRollbackMessage(source: CommandSourceStack): Component? = null
}
