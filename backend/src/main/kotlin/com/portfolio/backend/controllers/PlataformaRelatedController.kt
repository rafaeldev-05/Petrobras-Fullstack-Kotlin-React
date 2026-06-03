package com.portfolio.backend.controllers

import com.portfolio.backend.dtos.ConsumoEnergeticoResponse
import com.portfolio.backend.dtos.OcorrenciaResponse
import com.portfolio.backend.services.ConsumoEnergeticoService
import com.portfolio.backend.services.OcorrenciaOperacionalService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Relacionamentos de Plataformas")
@RestController
@RequestMapping("/api/plataformas")
class PlataformaRelatedController(
    private val consumoService: ConsumoEnergeticoService,
    private val ocorrenciaService: OcorrenciaOperacionalService
) {

    @Operation(summary = "Lista consumos energeticos de uma plataforma")
    @GetMapping("/{id}/consumos-energeticos")
    fun listarConsumos(@PathVariable id: Long): List<ConsumoEnergeticoResponse> =
        consumoService.listarPorPlataforma(id)

    @Operation(summary = "Lista ocorrencias de uma plataforma")
    @GetMapping("/{id}/ocorrencias")
    fun listarOcorrencias(@PathVariable id: Long): List<OcorrenciaResponse> =
        ocorrenciaService.listarPorPlataforma(id)
}
