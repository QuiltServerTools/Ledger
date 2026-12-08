package com.github.quiltservertools.ledger.testmod.commands

import com.github.quiltservertools.ledger.testmod.LedgerTest
import com.mojang.brigadier.tree.LiteralCommandNode
import net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument
import net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.minecraft.commands.arguments.StringArgument

object SearchCommand {
    fun build(): LiteralCommandNode<FabricClientCommandSource> =
        literal("search")
            .then(
                argument("param", StringArgument.greedyString())
                    .executes { LedgerTest.sendSearchQuery(StringArgument.getString(it, "param")); 1 }
            )
            .build()
}
