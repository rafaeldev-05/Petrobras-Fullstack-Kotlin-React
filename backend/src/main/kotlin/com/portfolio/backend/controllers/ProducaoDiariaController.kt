package com.portfolio.backend.controllers

import com.portfolio.backend.dtos.ProducaoDiariaRequest
import com.portfolio.backend.dtos.ProducaoDiariaResponse
import com.portfolio.backend.services.ProducaoDiariaService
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

@Tag(name = "Producoes Diarias")
@RestController
@RequestMapping("/api/producoes")
class ProducaoDiariaController(
    private val producaoService: ProducaoDiariaService
) {

    @Operation(summary = "Cria uma producao diaria")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun criar(@Valid @RequestBody request: ProducaoDiariaRequest): ProducaoDiariaResponse =
        producaoService.criar(request)

    @Operation(summary = "Lista producoes diarias")
    @GetMapping
    fun listar(): List<ProducaoDiariaResponse> =
        producaoService.listar()

    @Operation(summary = "Busca uma producao diaria por ID")
    @GetMapping("/{id}")
    fun buscar(@PathVariable id: Long): ProducaoDiariaResponse =
        producaoService.buscar(id)

    @Operation(summary = "Atualiza uma producao diaria")
    @PutMapping("/{id}")
    fun atualizar(
        @PathVariable id: Long,
        @Valid @RequestBody request: ProducaoDiariaRequest
    ): ProducaoDiariaResponse = producaoService.atualizar(id, request)

    @Operation(summary = "Remove uma producao diaria")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deletar(@PathVariable id: Long) =
        producaoService.deletar(id)
}
