package com.github.quiltservertools.ledger.commands.parameters

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.suggestions.SuggestionContext
import java.util.concurrent.CompletableFuture

class RollbackStatusParameter : SimpleParameter<Boolean>() {
    override fun parse(stringReader: StringReader): Boolean = BoolArgumentType.bool().parse(stringReader)

    override fun getSuggestions(
        context: CommandContext<out SuggestionContext>,
        builder: SuggestionsBuilder,
    ): CompletableFuture<Suggestions> = BoolArgumentType.bool().listSuggestions(context, builder)
}
