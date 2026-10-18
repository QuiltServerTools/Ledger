package com.github.quiltservertools.ledger.actions

import com.github.quiltservertools.ledger.utility.TextColorPallet
import com.github.quiltservertools.ledger.utility.literal
import net.minecraft.commands.CommandSourceStack
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.resources.Identifier
import net.minecraft.util.Util

/**
 * An entity was tied to or untied from a fence or another entity (e.g. a happy ghast). Only recorded,
 * without rollback or restore: the entity and the lead may have moved anywhere since.
 * extraData holds the holder's entity type when it is not a fence knot.
 */
abstract class LeashActionType(private val prepositionKey: String) : AbstractActionType() {
    override fun getTranslationType() = "entity"

    override fun getObjectMessage(source: CommandSourceStack): Component {
        val message = super.getObjectMessage(source)
        val holder = extraData?.let { Identifier.tryParse(it) } ?: return message

        return Component.empty().append(message)
            .append(" ".literal())
            .append(Component.translatableWithFallback(prepositionKey, prepositionKey.substringAfterLast('.')))
            .append(" ".literal())
            .append(
                Component.translatable(Util.makeDescriptionId("entity", holder))
                    .setStyle(TextColorPallet.secondaryVariant)
                    .withStyle { it.withHoverEvent(HoverEvent.ShowText(holder.toString().literal())) },
            )
    }

    override fun getRollbackMessage(source: CommandSourceStack): Component? = null
}
