package com.github.quiltservertools.ledger.actions

/** An entity was untied from a fence or another entity. */
class EntityUnleashActionType : LeashActionType("text.ledger.leash.from") {
    override val identifier = "entity-unleash"
}
