package org.onekash.parsely.tokenizer

internal data class Token(
    val type: TokenType,
    val text: String,
    val value: Any? = null,
    val originalText: String = text
)
