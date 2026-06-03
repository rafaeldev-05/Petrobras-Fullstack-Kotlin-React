package com.portfolio.backend.services

import com.portfolio.backend.dtos.ProducaoDiariaRequest
import com.portfolio.backend.dtos.ProducaoDiariaResponse
import com.portfolio.backend.exceptions.BusinessException
import com.portfolio.backend.exceptions.NotFoundException
import com.portfolio.backend.models.entities.ProducaoDiaria
import com.portfolio.backend.models.entities.StatusPoco
import com.portfolio.backend.repositories.ProducaoDiariaRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode

@Service
@Transactional(readOnly = true)
class ProducaoDiariaService(
    private val producaoRepository: ProducaoDiariaRepository,
    private val pocoService: PocoService,
    private val plataformaStatusService: PlataformaStatusService
) {

    fun listar(): List<ProducaoDiariaResponse> =
        producaoRepository.findAll().map { it.toResponse() }

    fun listarPorPoco(pocoId: Long): List<ProducaoDiariaResponse> =
        producaoRepository.findByPocoIdOrderByDataDesc(pocoId).map { it.toResponse() }

    fun buscar(id: Long): ProducaoDiariaResponse =
        findEntity(id).toResponse()

    @Transactional
    fun criar(request: ProducaoDiariaRequest): ProducaoDiariaResponse {
        val poco = pocoService.findEntity(request.pocoId)
        if (producaoRepository.existsByPocoIdAndData(request.pocoId, request.data)) {
            throw BusinessException("Ja existe producao registrada para este poco nesta data.")
        }

        val eficiencia = calcularEficiencia(request.barrisProduzidos, poco.metaProducaoDiariaBarris)
        val producao = producaoRepository.save(
            ProducaoDiaria(
                poco = poco,
                data = request.data,
                barrisProduzidos = request.barrisProduzidos,
                gasProduzidoM3 = request.gasProduzidoM3,
                eficienciaPercentual = eficiencia,
                observacoes = request.observacoes
            )
        )

        atualizarStatusPocoPorEficiencia(poco, eficiencia)
        plataformaStatusService.recalcular(poco.plataforma.id!!)
        return producao.toResponse()
    }

    @Transactional
    fun atualizar(id: Long, request: ProducaoDiariaRequest): ProducaoDiariaResponse {
        val producao = findEntity(id)
        val pocoAnterior = producao.poco
        val poco = pocoService.findEntity(request.pocoId)
        if (producaoRepository.existsByPocoIdAndDataAndIdNot(request.pocoId, request.data, id)) {
            throw BusinessException("Ja existe producao registrada para este poco nesta data.")
        }

        val eficiencia = calcularEficiencia(request.barrisProduzidos, poco.metaProducaoDiariaBarris)
        producao.poco = poco
        producao.data = request.data
        producao.barrisProduzidos = request.barrisProduzidos
        producao.gasProduzidoM3 = request.gasProduzidoM3
        producao.eficienciaPercentual = eficiencia
        producao.observacoes = request.observacoes

        val atualizada = producaoRepository.save(producao)
        atualizarStatusPocoPorEficiencia(poco, eficiencia)
        plataformaStatusService.recalcular(pocoAnterior.plataforma.id!!)
        plataformaStatusService.recalcular(poco.plataforma.id!!)
        return atualizada.toResponse()
    }

    @Transactional
    fun deletar(id: Long) {
        val producao = findEntity(id)
        val plataformaId = producao.poco.plataforma.id!!
        producaoRepository.delete(producao)
        plataformaStatusService.recalcular(plataformaId)
    }

    fun findEntity(id: Long): ProducaoDiaria =
        producaoRepository.findById(id).orElseThrow { NotFoundException("Producao diaria nao encontrada.") }

    private fun calcularEficiencia(barris: BigDecimal, meta: BigDecimal): BigDecimal =
        barris.multiply(BigDecimal("100")).divide(meta, 2, RoundingMode.HALF_UP)

    private fun atualizarStatusPocoPorEficiencia(
        poco: com.portfolio.backend.models.entities.Poco,
        eficiencia: BigDecimal
    ) {
        poco.status = when {
            eficiencia < BigDecimal("80") -> StatusPoco.CRITICO
            eficiencia < BigDecimal("95") -> StatusPoco.ATENCAO
            else -> StatusPoco.OPERANDO
        }
    }
}
