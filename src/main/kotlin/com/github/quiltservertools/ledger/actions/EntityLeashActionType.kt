package com.github.quiltservertools.ledger.actions

/** An entity was tied to a fence or another entity with a lead. */
class EntityLeashActionType : LeashActionType("text.ledger.leash.to") {
    override val identifier = "entity-leash"
}
