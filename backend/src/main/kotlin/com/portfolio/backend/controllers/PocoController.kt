package com.portfolio.backend.controllers

import com.portfolio.backend.dtos.PocoRequest
import com.portfolio.backend.dtos.PocoResponse
import com.portfolio.backend.dtos.ProducaoDiariaResponse
import com.portfolio.backend.services.PocoService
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

@Tag(name = "Pocos")
@RestController
@RequestMapping("/api/pocos")
class PocoController(
    private val pocoService: PocoService,
    private val producaoService: ProducaoDiariaService
) {

    @Operation(summary = "Cria um poco")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun criar(@Valid @RequestBody request: PocoRequest): PocoResponse =
        pocoService.criar(request)

    @Operation(summary = "Lista pocos")
    @GetMapping
    fun listar(): List<PocoResponse> =
        pocoService.listar()

    @Operation(summary = "Busca um poco por ID")
    @GetMapping("/{id}")
    fun buscar(@PathVariable id: Long): PocoResponse =
        pocoService.buscar(id)

    @Operation(summary = "Lista producoes de um poco")
    @GetMapping("/{id}/producoes")
    fun listarProducoes(@PathVariable id: Long): List<ProducaoDiariaResponse> =
        producaoService.listarPorPoco(id)

    @Operation(summary = "Atualiza um poco")
    @PutMapping("/{id}")
    fun atualizar(
        @PathVariable id: Long,
        @Valid @RequestBody request: PocoRequest
    ): PocoResponse = pocoService.atualizar(id, request)

    @Operation(summary = "Remove um poco")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deletar(@PathVariable id: Long) =
        pocoService.deletar(id)
}
