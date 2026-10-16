package com.github.quiltservertools.ledger.actions

import net.minecraft.commands.CommandSourceStack
import net.minecraft.network.chat.Component

/**
 * An entity was untied from a fence. Only recorded, without rollback or restore: the entity
 * and the lead may have moved anywhere since.
 */
class EntityUnleashActionType : AbstractActionType() {
    override val identifier = "entity-unleash"

    override fun getTranslationType() = "entity"

    override fun getRollbackMessage(source: CommandSourceStack): Component? = null
}
