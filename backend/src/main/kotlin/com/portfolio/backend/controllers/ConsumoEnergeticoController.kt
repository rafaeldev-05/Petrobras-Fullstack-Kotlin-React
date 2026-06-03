package com.portfolio.backend.controllers

import com.portfolio.backend.dtos.ConsumoEnergeticoRequest
import com.portfolio.backend.dtos.ConsumoEnergeticoResponse
import com.portfolio.backend.services.ConsumoEnergeticoService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Consumos Energeticos")
@RestController
@RequestMapping("/api/consumos-energeticos")
class ConsumoEnergeticoController(
    private val consumoService: ConsumoEnergeticoService
) {

    @Operation(summary = "Cria um consumo energetico")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun criar(@Valid @RequestBody request: ConsumoEnergeticoRequest): ConsumoEnergeticoResponse =
        consumoService.criar(request)

    @Operation(summary = "Lista consumos energeticos")
    @GetMapping
    fun listar(): List<ConsumoEnergeticoResponse> =
        consumoService.listar()

    @Operation(summary = "Busca um consumo energetico por ID")
    @GetMapping("/{id}")
    fun buscar(@PathVariable id: Long): ConsumoEnergeticoResponse =
        consumoService.buscar(id)

    @Operation(summary = "Lista consumos energeticos de uma plataforma")
    @GetMapping("/plataforma/{plataformaId}")
    fun listarPorPlataforma(@PathVariable plataformaId: Long): List<ConsumoEnergeticoResponse> =
        consumoService.listarPorPlataforma(plataformaId)

    @Operation(summary = "Atualiza um consumo energetico")
    @PutMapping("/{id}")
    fun atualizar(
        @PathVariable id: Long,
        @Valid @RequestBody request: ConsumoEnergeticoRequest
    ): ConsumoEnergeticoResponse = consumoService.atualizar(id, request)

    @Operation(summary = "Remove um consumo energetico")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deletar(@PathVariable id: Long) =
        consumoService.deletar(id)
}
