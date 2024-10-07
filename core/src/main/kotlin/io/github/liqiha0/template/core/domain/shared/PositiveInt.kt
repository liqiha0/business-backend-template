package io.github.liqiha0.template.core.domain.shared

@JvmInline
value class PositiveInt(val value: Int) : Comparable<PositiveInt> {
    init {
        require(value > 0) { "must be > 0" }
    }

    override fun toString(): String = value.toString()
    override fun compareTo(other: PositiveInt): Int = value.compareTo(other.value)

    operator fun compareTo(other: Int): Int = value.compareTo(other)
    operator fun compareTo(other: NonNegativeInt): Int = value.compareTo(other.value)
}

operator fun Int.compareTo(other: PositiveInt): Int = this.compareTo(other.value)

