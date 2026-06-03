package com.portfolio.backend.controllers

import com.portfolio.backend.dtos.FecharOcorrenciaRequest
import com.portfolio.backend.dtos.OcorrenciaRequest
import com.portfolio.backend.dtos.OcorrenciaResponse
import com.portfolio.backend.services.OcorrenciaOperacionalService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@Tag(name = "Ocorrencias Operacionais")
@RestController
@RequestMapping("/api/ocorrencias")
class OcorrenciaOperacionalController(
    private val ocorrenciaService: OcorrenciaOperacionalService
) {

    @Operation(summary = "Cria uma ocorrencia operacional")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun criar(@Valid @RequestBody request: OcorrenciaRequest): OcorrenciaResponse =
        ocorrenciaService.criar(request)

    @Operation(summary = "Lista ocorrencias operacionais")
    @GetMapping
    fun listar(): List<OcorrenciaResponse> =
        ocorrenciaService.listar()

    @Operation(summary = "Busca uma ocorrencia operacional por ID")
    @GetMapping("/{id}")
    fun buscar(@PathVariable id: Long): OcorrenciaResponse =
        ocorrenciaService.buscar(id)

    @Operation(summary = "Atualiza uma ocorrencia operacional")
    @PutMapping("/{id}")
    fun atualizar(
        @PathVariable id: Long,
        @Valid @RequestBody request: OcorrenciaRequest
    ): OcorrenciaResponse = ocorrenciaService.atualizar(id, request)

    @Operation(summary = "Fecha uma ocorrencia operacional")
    @PatchMapping("/{id}/fechar")
    fun fechar(
        @PathVariable id: Long,
        @Valid @RequestBody request: FecharOcorrenciaRequest
    ): OcorrenciaResponse = ocorrenciaService.fechar(id, request)

    @Operation(summary = "Remove uma ocorrencia operacional")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deletar(@PathVariable id: Long) =
        ocorrenciaService.deletar(id)
}
