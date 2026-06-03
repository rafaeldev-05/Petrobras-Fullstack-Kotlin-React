package com.portfolio.backend.services

import com.portfolio.backend.dtos.PlataformaRequest
import com.portfolio.backend.dtos.PlataformaResponse
import com.portfolio.backend.exceptions.BusinessException
import com.portfolio.backend.exceptions.NotFoundException
import com.portfolio.backend.models.entities.Plataforma
import com.portfolio.backend.repositories.PlataformaRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class PlataformaService(
    private val plataformaRepository: PlataformaRepository
) {

    fun listar(): List<PlataformaResponse> =
        plataformaRepository.findAll().map { it.toResponse() }

    fun buscar(id: Long): PlataformaResponse =
        findEntity(id).toResponse()

    @Transactional
    fun criar(request: PlataformaRequest): PlataformaResponse {
        if (plataformaRepository.existsByCodigo(request.codigo)) {
            throw BusinessException("Ja existe uma plataforma com o codigo informado.")
        }

        return plataformaRepository.save(
            Plataforma(
                nome = request.nome,
                codigo = request.codigo,
                localizacao = request.localizacao,
                bacia = request.bacia,
                tipo = request.tipo,
                status = request.status,
                metaProducaoDiariaBarris = request.metaProducaoDiariaBarris,
                dataInicioOperacao = request.dataInicioOperacao
            )
        ).toResponse()
    }

    @Transactional
    fun atualizar(id: Long, request: PlataformaRequest): PlataformaResponse {
        val plataforma = findEntity(id)
        plataforma.nome = request.nome
        plataforma.codigo = request.codigo
        plataforma.localizacao = request.localizacao
        plataforma.bacia = request.bacia
        plataforma.tipo = request.tipo
        plataforma.status = request.status
        plataforma.metaProducaoDiariaBarris = request.metaProducaoDiariaBarris
        plataforma.dataInicioOperacao = request.dataInicioOperacao
        return plataformaRepository.save(plataforma).toResponse()
    }

    @Transactional
    fun deletar(id: Long) {
        val plataforma = findEntity(id)
        plataformaRepository.delete(plataforma)
    }

    fun findEntity(id: Long): Plataforma =
        plataformaRepository.findById(id)
            .orElseThrow { NotFoundException("Plataforma nao encontrada.") }
}
