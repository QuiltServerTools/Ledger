package com.github.quiltservertools.ledger.commands.parameters

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.suggestions.SuggestionContext
import java.util.concurrent.CompletableFuture

abstract class SimpleParameter<T> {
    abstract fun parse(stringReader: StringReader): T

    abstract fun getSuggestions(
        context: CommandContext<out SuggestionContext>,
        builder: SuggestionsBuilder,
    ): CompletableFuture<Suggestions>
}
