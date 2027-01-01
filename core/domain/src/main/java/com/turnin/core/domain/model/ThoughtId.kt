package com.turnin.core.domain.model

@JvmInline
value class ThoughtId private constructor(val value: Long) {
    /**
     * 생각 ID VO
     */
    companion object {
        operator fun invoke(value: Long): ThoughtId = ThoughtId(value)
    }
}
