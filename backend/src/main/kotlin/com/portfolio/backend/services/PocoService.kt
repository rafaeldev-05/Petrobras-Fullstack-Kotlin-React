package com.portfolio.backend.services

import com.portfolio.backend.dtos.PocoRequest
import com.portfolio.backend.dtos.PocoResponse
import com.portfolio.backend.exceptions.BusinessException
import com.portfolio.backend.exceptions.NotFoundException
import com.portfolio.backend.models.entities.Poco
import com.portfolio.backend.repositories.PocoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class PocoService(
    private val pocoRepository: PocoRepository,
    private val plataformaService: PlataformaService,
    private val plataformaStatusService: PlataformaStatusService
) {

    fun listar(): List<PocoResponse> =
        pocoRepository.findAll().map { it.toResponse() }

    fun listarPorPlataforma(plataformaId: Long): List<PocoResponse> =
        pocoRepository.findByPlataformaId(plataformaId).map { it.toResponse() }

    fun buscar(id: Long): PocoResponse =
        findEntity(id).toResponse()

    @Transactional
    fun criar(request: PocoRequest): PocoResponse {
        if (pocoRepository.existsByCodigo(request.codigo)) {
            throw BusinessException("Ja existe um poco com o codigo informado.")
        }

        val plataforma = plataformaService.findEntity(request.plataformaId)
        val poco = pocoRepository.save(
            Poco(
                nome = request.nome,
                codigo = request.codigo,
                plataforma = plataforma,
                status = request.status,
                profundidadeMetros = request.profundidadeMetros,
                dataInicioOperacao = request.dataInicioOperacao,
                metaProducaoDiariaBarris = request.metaProducaoDiariaBarris
            )
        )
        plataformaStatusService.recalcular(plataforma.id!!)
        return poco.toResponse()
    }

    @Transactional
    fun atualizar(id: Long, request: PocoRequest): PocoResponse {
        val poco = findEntity(id)
        val plataformaAnteriorId = poco.plataforma.id!!
        val plataforma = plataformaService.findEntity(request.plataformaId)
        poco.nome = request.nome
        poco.codigo = request.codigo
        poco.plataforma = plataforma
        poco.status = request.status
        poco.profundidadeMetros = request.profundidadeMetros
        poco.dataInicioOperacao = request.dataInicioOperacao
        poco.metaProducaoDiariaBarris = request.metaProducaoDiariaBarris
        val atualizado = pocoRepository.save(poco)
        plataformaStatusService.recalcular(plataformaAnteriorId)
        plataformaStatusService.recalcular(plataforma.id!!)
        return atualizado.toResponse()
    }

    @Transactional
    fun deletar(id: Long) {
        val poco = findEntity(id)
        val plataformaId = poco.plataforma.id!!
        pocoRepository.delete(poco)
        plataformaStatusService.recalcular(plataformaId)
    }

    fun findEntity(id: Long): Poco =
        pocoRepository.findById(id).orElseThrow { NotFoundException("Poco nao encontrado.") }
}
