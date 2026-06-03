package com.portfolio.backend.services

import com.portfolio.backend.dtos.FecharOcorrenciaRequest
import com.portfolio.backend.dtos.OcorrenciaRequest
import com.portfolio.backend.dtos.OcorrenciaResponse
import com.portfolio.backend.exceptions.BusinessException
import com.portfolio.backend.exceptions.NotFoundException
import com.portfolio.backend.models.entities.OcorrenciaOperacional
import com.portfolio.backend.models.entities.StatusOcorrencia
import com.portfolio.backend.repositories.OcorrenciaOperacionalRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class OcorrenciaOperacionalService(
    private val ocorrenciaRepository: OcorrenciaOperacionalRepository,
    private val plataformaService: PlataformaService,
    private val pocoService: PocoService,
    private val plataformaStatusService: PlataformaStatusService
) {

    fun listar(): List<OcorrenciaResponse> =
        ocorrenciaRepository.findAll().map { it.toResponse() }

    fun listarPorPlataforma(plataformaId: Long): List<OcorrenciaResponse> =
        ocorrenciaRepository.findByPlataformaIdOrderByDataAberturaDesc(plataformaId).map { it.toResponse() }

    fun buscar(id: Long): OcorrenciaResponse =
        findEntity(id).toResponse()

    @Transactional
    fun criar(request: OcorrenciaRequest): OcorrenciaResponse {
        validarFechamento(request.status, request.dataFechamento)
        val plataforma = plataformaService.findEntity(request.plataformaId)
        val poco = request.pocoId?.let { pocoService.findEntity(it) }
        if (poco != null && poco.plataforma.id != plataforma.id) {
            throw BusinessException("O poco informado nao pertence a plataforma da ocorrencia.")
        }

        val ocorrencia = ocorrenciaRepository.save(
            OcorrenciaOperacional(
                plataforma = plataforma,
                poco = poco,
                tipo = request.tipo,
                severidade = request.severidade,
                status = request.status,
                descricao = request.descricao,
                dataAbertura = request.dataAbertura,
                dataFechamento = request.dataFechamento
            )
        )
        plataformaStatusService.recalcular(plataforma.id!!)
        return ocorrencia.toResponse()
    }

    @Transactional
    fun atualizar(id: Long, request: OcorrenciaRequest): OcorrenciaResponse {
        validarFechamento(request.status, request.dataFechamento)
        val ocorrencia = findEntity(id)
        val plataformaAnteriorId = ocorrencia.plataforma.id!!
        val plataforma = plataformaService.findEntity(request.plataformaId)
        val poco = request.pocoId?.let { pocoService.findEntity(it) }
        if (poco != null && poco.plataforma.id != plataforma.id) {
            throw BusinessException("O poco informado nao pertence a plataforma da ocorrencia.")
        }

        ocorrencia.plataforma = plataforma
        ocorrencia.poco = poco
        ocorrencia.tipo = request.tipo
        ocorrencia.severidade = request.severidade
        ocorrencia.status = request.status
        ocorrencia.descricao = request.descricao
        ocorrencia.dataAbertura = request.dataAbertura
        ocorrencia.dataFechamento = request.dataFechamento
        val atualizada = ocorrenciaRepository.save(ocorrencia)
        plataformaStatusService.recalcular(plataformaAnteriorId)
        plataformaStatusService.recalcular(plataforma.id!!)
        return atualizada.toResponse()
    }

    @Transactional
    fun fechar(id: Long, request: FecharOcorrenciaRequest): OcorrenciaResponse {
        val ocorrencia = findEntity(id)
        ocorrencia.status = StatusOcorrencia.RESOLVIDA
        ocorrencia.dataFechamento = request.dataFechamento
        val fechada = ocorrenciaRepository.save(ocorrencia)
        plataformaStatusService.recalcular(ocorrencia.plataforma.id!!)
        return fechada.toResponse()
    }

    @Transactional
    fun deletar(id: Long) {
        val ocorrencia = findEntity(id)
        val plataformaId = ocorrencia.plataforma.id!!
        ocorrenciaRepository.delete(ocorrencia)
        plataformaStatusService.recalcular(plataformaId)
    }

    fun findEntity(id: Long): OcorrenciaOperacional =
        ocorrenciaRepository.findById(id).orElseThrow { NotFoundException("Ocorrencia operacional nao encontrada.") }

    private fun validarFechamento(status: StatusOcorrencia, dataFechamento: java.time.LocalDateTime?) {
        if (status == StatusOcorrencia.RESOLVIDA && dataFechamento == null) {
            throw BusinessException("Nao e permitido fechar ocorrencia sem dataFechamento.")
        }
    }
}
