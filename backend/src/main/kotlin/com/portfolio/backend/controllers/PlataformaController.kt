package com.portfolio.backend.controllers

import com.portfolio.backend.dtos.PlataformaRequest
import com.portfolio.backend.dtos.PlataformaResponse
import com.portfolio.backend.dtos.PocoResponse
import com.portfolio.backend.services.PlataformaService
import com.portfolio.backend.services.PocoService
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

@Tag(name = "Plataformas")
@RestController
@RequestMapping("/api/plataformas")
class PlataformaController(
    private val plataformaService: PlataformaService,
    private val pocoService: PocoService
) {

    @Operation(summary = "Cria uma plataforma")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun criar(@Valid @RequestBody request: PlataformaRequest): PlataformaResponse =
        plataformaService.criar(request)

    @Operation(summary = "Lista plataformas")
    @GetMapping
    fun listar(): List<PlataformaResponse> =
        plataformaService.listar()

    @Operation(summary = "Busca uma plataforma por ID")
    @GetMapping("/{id}")
    fun buscar(@PathVariable id: Long): PlataformaResponse =
        plataformaService.buscar(id)

    @Operation(summary = "Lista pocos de uma plataforma")
    @GetMapping("/{id}/pocos")
    fun listarPocos(@PathVariable id: Long): List<PocoResponse> =
        pocoService.listarPorPlataforma(id)

    @Operation(summary = "Atualiza uma plataforma")
    @PutMapping("/{id}")
    fun atualizar(
        @PathVariable id: Long,
        @Valid @RequestBody request: PlataformaRequest
    ): PlataformaResponse = plataformaService.atualizar(id, request)

    @Operation(summary = "Remove uma plataforma")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deletar(@PathVariable id: Long) =
        plataformaService.deletar(id)
}
