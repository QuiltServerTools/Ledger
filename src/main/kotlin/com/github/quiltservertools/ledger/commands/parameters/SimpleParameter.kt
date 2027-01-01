package com.github.quiltservertools.ledger.commands.parameters

import com.mojang.brigadier.StringReader
import net.minecraft.commands.suggestions.SuggestionContext

abstract class SimpleParameter<T> : SuggestionContext.Provider {
    abstract fun parse(stringReader: StringReader): T
}
