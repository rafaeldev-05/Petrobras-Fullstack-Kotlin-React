package com.portfolio.backend.controllers

import com.portfolio.backend.dtos.HealthResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

@RestController
@RequestMapping("/api/health")
class HealthController {

    @GetMapping
    fun health(): HealthResponse =
        HealthResponse(status = "UP", timestamp = Instant.now())
}
