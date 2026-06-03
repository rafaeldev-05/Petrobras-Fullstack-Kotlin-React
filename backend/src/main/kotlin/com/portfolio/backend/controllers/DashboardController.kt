package com.portfolio.backend.controllers

import com.portfolio.backend.dtos.DashboardResumoResponse
import com.portfolio.backend.services.DashboardService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Dashboard")
@RestController
@RequestMapping("/api/dashboard")
class DashboardController(
    private val dashboardService: DashboardService
) {

    @Operation(summary = "Retorna resumo operacional do PetroVision")
    @GetMapping("/resumo")
    fun resumo(): DashboardResumoResponse =
        dashboardService.resumo()
}
