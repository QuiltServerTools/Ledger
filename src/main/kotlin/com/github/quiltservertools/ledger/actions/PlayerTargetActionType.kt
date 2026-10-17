package com.github.quiltservertools.ledger.actions

import com.github.quiltservertools.ledger.utility.TextColorPallet
import com.github.quiltservertools.ledger.utility.literal
import net.minecraft.commands.CommandSourceStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.TagParser
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.resources.Identifier
import net.minecraft.util.Util

/**
 * An action done to another player. The victim is stored in extraData instead of objectState: a
 * player's full NBT (inventory, ender chest) is far too large to keep for every hit. Only recorded,
 * there is nothing to roll back.
 */
abstract class PlayerTargetActionType : AbstractActionType() {
    override fun getTranslationType() = "entity"

    override fun getRollbackMessage(source: CommandSourceStack): Component? = null

    override fun getObjectMessage(source: CommandSourceStack): Component {
        val data = TagParser.parseCompoundFully(extraData ?: "{}")
        val details = Component.empty()

        data.getString(VICTIM_UUID).ifPresent { details.append(it.literal()) }
        data.getFloat(DAMAGE).ifPresent {
            details.append("\n".literal()).append(Component.translatable("text.ledger.hit.damage", "%.1f".format(it)))
        }
        data.getString(WEAPON).ifPresent {
            details.append("\n".literal()).append(Component.translatable("text.ledger.hit.weapon", it))
        }
        data.getString(PROJECTILE).map { Identifier.tryParse(it) }.ifPresent {
            details.append("\n".literal()).append(
                Component.translatable(
                    "text.ledger.hit.projectile",
                    Component.translatable(Util.makeDescriptionId("entity", it)),
                ),
            )
        }

        return data.getStringOr(VICTIM_NAME, "?").literal()
            .setStyle(TextColorPallet.secondaryVariant)
            .withStyle { it.withHoverEvent(HoverEvent.ShowText(details)) }
    }

    companion object {
        const val VICTIM_NAME = "victim"
        const val VICTIM_UUID = "victim_uuid"
        const val DAMAGE = "damage"
        const val WEAPON = "weapon"
        const val PROJECTILE = "projectile"

        fun victimData(name: String, uuid: String): CompoundTag = CompoundTag().apply {
            putString(VICTIM_NAME, name)
            putString(VICTIM_UUID, uuid)
        }
    }
}
