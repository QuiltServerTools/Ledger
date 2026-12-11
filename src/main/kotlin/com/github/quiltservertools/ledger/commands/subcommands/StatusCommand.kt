package com.github.quiltservertools.ledger.commands.subcommands

import com.github.quiltservertools.ledger.Ledger
import com.github.quiltservertools.ledger.commands.BuildableCommand
import com.github.quiltservertools.ledger.commands.CommandConsts
import com.github.quiltservertools.ledger.commands.requirePermission
import com.github.quiltservertools.ledger.database.ActionQueueService
import com.github.quiltservertools.ledger.database.DatabaseManager
import com.github.quiltservertools.ledger.utility.Context
import com.github.quiltservertools.ledger.utility.LiteralNode
import com.github.quiltservertools.ledger.utility.TextColorPallet
import com.github.quiltservertools.ledger.utility.literal
import com.github.quiltservertools.ledger.utility.translate
import kotlinx.coroutines.launch
import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.api.SemanticVersion
import net.minecraft.commands.Commands
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import java.net.URI

object StatusCommand : BuildableCommand {
    override fun build(): LiteralNode = Commands.literal("status")
        .requires(requirePermission("ledger.commands.status", CommandConsts.PERMISSION_LEVEL))
        .executes { status(it) }
        .build()

    private fun status(context: Context): Int {
        Ledger.launch {
            val source = context.source
            source.sendSystemMessage(
                Component.translatable("text.ledger.header.status")
                    .setStyle(TextColorPallet.primary),
            )
            source.sendSystemMessage(
                Component.translatable(
                    "text.ledger.status.queue",
                    ActionQueueService.size.toString().literal()
                        .setStyle(TextColorPallet.secondaryVariant),
                ).setStyle(TextColorPallet.secondary),
            )
            source.sendSystemMessage(
                Component.translatable(
                    "text.ledger.status.version",
                    getVersion().friendlyString.literal()
                        .setStyle(TextColorPallet.secondaryVariant),
                ).setStyle(TextColorPallet.secondary),
            )
            source.sendSystemMessage(
                Component.translatable(
                    "text.ledger.status.db_type",
                    DatabaseManager.databaseType.literal()
                        .setStyle(TextColorPallet.secondaryVariant),
                ).setStyle(TextColorPallet.secondary),
            )
            source.sendSystemMessage(
                Component.translatable(
                    "text.ledger.status.discord",
                    "text.ledger.status.discord.join".translate()
                        .setStyle(TextColorPallet.secondaryVariant)
                        .withStyle {
                            it.withClickEvent(
                                ClickEvent.OpenUrl(
                                    URI("https://discord.gg/FpRNYrQaGP"),
                                ),
                            )
                        },
                ).setStyle(TextColorPallet.secondary),
            )
            source.sendSystemMessage(
                Component.translatable(
                    "text.ledger.status.wiki",
                    "text.ledger.status.wiki.view".translate()
                        .setStyle(TextColorPallet.secondaryVariant)
                        .withStyle {
                            it.withClickEvent(
                                ClickEvent.OpenUrl(
                                    URI("https://www.quiltservertools.net/Ledger/${getVersion().friendlyString}/"),
                                ),
                            )
                        },
                ).setStyle(TextColorPallet.secondary),
            )
        }

        return 1
    }

    private fun getVersion() = SemanticVersion.parse(
        FabricLoader.getInstance().getModContainer(Ledger.MOD_ID).get().metadata.version.friendlyString,
    )
}
