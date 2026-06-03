package com.portfolio.backend.dtos

import java.time.Instant

data class HealthResponse(
    val status: String,
    val timestamp: Instant
)
