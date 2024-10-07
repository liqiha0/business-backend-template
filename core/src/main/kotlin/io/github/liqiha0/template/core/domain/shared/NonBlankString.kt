package io.github.liqiha0.template.core.domain.shared

import java.util.stream.IntStream

@JvmInline
value class NonBlankString(val value: String) : CharSequence by value {
    init {
        require(value.isNotBlank())
    }

    override fun toString(): String = value
    override fun chars(): IntStream = value.chars()
    override fun codePoints(): IntStream = value.codePoints()
}

fun String.toNonBlankString() = NonBlankString(this)