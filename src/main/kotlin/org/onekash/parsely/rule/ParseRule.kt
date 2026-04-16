package org.onekash.parsely.rule

import org.onekash.parsely.tokenizer.Token

internal fun interface ParseRule {
    fun apply(tokens: List<Token>, context: ParseContext)
}
