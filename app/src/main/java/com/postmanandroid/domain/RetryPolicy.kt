package com.postmanandroid.domain

data class RetryPolicy (
    val maxAttempts: Int = 3,
    val delayMillis: Long = 3_000
)

