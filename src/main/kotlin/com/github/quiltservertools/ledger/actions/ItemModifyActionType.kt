package com.github.quiltservertools.ledger.actions

import com.github.quiltservertools.ledger.utility.NbtUtils
import com.github.quiltservertools.ledger.utility.TextColorPallet
import com.github.quiltservertools.ledger.utility.literal
import net.minecraft.commands.CommandSourceStack
import net.minecraft.core.Holder
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.MutableComponent
import net.minecraft.server.MinecraftServer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.ItemEnchantments
import net.minecraft.world.level.block.entity.BannerPatternLayers

/**
 * Only records the change: the item may have moved anywhere since, so there is nothing to roll back
 * or restore. extraData holds the modified stack, oldObjectState the stack before the change.
 * Logged for renames, enchanting, repairing, smithing upgrades and trims, grindstone and loom use.
 */
class ItemModifyActionType : AbstractActionType() {
    override val identifier = "item-change"

    // Not used
    override fun getTranslationType(): String = "item"

    private fun getStack(server: MinecraftServer, tag: String?): ItemStack = NbtUtils.itemFromProperties(
        tag,
        objectIdentifier,
        server.registryAccess(),
    )

    override fun getObjectMessage(source: CommandSourceStack): Component {
        val newStack = getStack(source.server, extraData)
        val oldStack = getStack(source.server, oldObjectState)

        val message = "${newStack.count} ".literal().append(
            newStack.itemName,
        ).setStyle(TextColorPallet.secondaryVariant).withStyle {
            it.withHoverEvent(
                HoverEvent.ShowItem(
                    ItemStackTemplate(newStack.item, newStack.componentsPatch),
                ),
            )
        }

        val changes = describeChanges(oldStack, newStack)
        if (changes.isNotEmpty()) {
            val details = " (".literal()
            changes.forEachIndexed { index, change ->
                if (index > 0) details.append(", ")
                details.append(change)
            }
            message.append(details.append(")").setStyle(TextColorPallet.secondary))
        }

        return message
    }

    override fun getRollbackMessage(source: CommandSourceStack): Component? = null

    private fun describeChanges(oldStack: ItemStack, newStack: ItemStack): List<Component> {
        val changes = mutableListOf<Component>()

        if (oldStack.item != newStack.item) {
            changes += Component.empty().append(oldStack.itemName).append(" → ").append(newStack.itemName)
        }

        if (oldStack.get(DataComponents.CUSTOM_NAME) != newStack.get(DataComponents.CUSTOM_NAME)) {
            changes += "\"".literal().append(
                oldStack.hoverName,
            ).append("\" → \"").append(newStack.hoverName).append("\"")
        }

        changes += describeEnchantments(
            enchantmentsOf(oldStack),
            enchantmentsOf(newStack),
        )

        if (newStack.isDamageableItem && newStack.damageValue < oldStack.damageValue) {
            changes += Component.translatableWithFallback(
                "text.ledger.item_change.repaired",
                "repaired %s",
                oldStack.damageValue - newStack.damageValue,
            )
        }

        val oldTrim = oldStack.get(DataComponents.TRIM)
        val newTrim = newStack.get(DataComponents.TRIM)
        if (oldTrim != newTrim) {
            changes += if (newTrim != null) {
                "+".literal().append(newTrim.pattern().value().copyWithStyle(newTrim.material()))
            } else {
                "-".literal().append(oldTrim!!.pattern().value().copyWithStyle(oldTrim.material()))
            }
        }

        val oldLayers = oldStack.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers()
        val newLayers = newStack.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY).layers()
        if (newLayers.size > oldLayers.size && newLayers.subList(0, oldLayers.size) == oldLayers) {
            newLayers.subList(
                oldLayers.size,
                newLayers.size,
            ).forEach { changes += "+".literal().append(it.description()) }
        } else if (oldLayers != newLayers) {
            changes += Component.translatableWithFallback("text.ledger.item_change.patterns", "patterns changed")
        }

        return changes
    }

    // Enchanted books keep their enchantments in a separate component
    private fun enchantmentsOf(stack: ItemStack): Map<Holder<Enchantment>, Int> {
        val result = mutableMapOf<Holder<Enchantment>, Int>()
        for (type in listOf(DataComponents.ENCHANTMENTS, DataComponents.STORED_ENCHANTMENTS)) {
            stack.getOrDefault(type, ItemEnchantments.EMPTY).entrySet().forEach { result[it.key] = it.intValue }
        }
        return result
    }

    private fun describeEnchantments(
        old: Map<Holder<Enchantment>, Int>,
        new: Map<Holder<Enchantment>, Int>,
    ): List<Component> {
        val changes = mutableListOf<Component>()
        old.filter { (enchantment, level) -> new[enchantment] != level }.forEach { (enchantment, level) ->
            changes += prefixed("-", Enchantment.getFullname(enchantment, level))
        }
        new.filter { (enchantment, level) -> old[enchantment] != level }.forEach { (enchantment, level) ->
            changes += prefixed("+", Enchantment.getFullname(enchantment, level))
        }
        return changes
    }

    private fun prefixed(prefix: String, component: Component): MutableComponent = prefix.literal().append(component)
}
