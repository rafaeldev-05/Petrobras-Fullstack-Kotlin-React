package com.portfolio.backend.services

import com.portfolio.backend.dtos.DashboardResumoResponse
import com.portfolio.backend.dtos.SerieValorResponse
import com.portfolio.backend.models.entities.StatusOcorrencia
import com.portfolio.backend.models.entities.StatusPlataforma
import com.portfolio.backend.repositories.ConsumoEnergeticoRepository
import com.portfolio.backend.repositories.OcorrenciaOperacionalRepository
import com.portfolio.backend.repositories.PlataformaRepository
import com.portfolio.backend.repositories.PocoRepository
import com.portfolio.backend.repositories.ProducaoDiariaRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

@Service
class DashboardService(
    private val plataformaRepository: PlataformaRepository,
    private val pocoRepository: PocoRepository,
    private val producaoRepository: ProducaoDiariaRepository,
    private val consumoRepository: ConsumoEnergeticoRepository,
    private val ocorrenciaRepository: OcorrenciaOperacionalRepository
) {

    @Transactional(readOnly = true)
    fun resumo(): DashboardResumoResponse {
        val today = LocalDate.now()
        val start = today.withDayOfMonth(1)
        val end = today.withDayOfMonth(today.lengthOfMonth())
        val producoesMes = producaoRepository.findByDataBetween(start, end)
        val consumosMes = consumoRepository.findByDataBetween(start, end)

        return DashboardResumoResponse(
            totalPlataformas = plataformaRepository.count(),
            totalPocos = pocoRepository.count(),
            producaoTotalMes = producoesMes.fold(BigDecimal.ZERO) { acc, item -> acc + item.barrisProduzidos },
            consumoEnergeticoTotalMes = consumosMes.fold(BigDecimal.ZERO) { acc, item -> acc + item.mwhConsumidos },
            ocorrenciasAbertas = ocorrenciaRepository.countByStatusIn(openStatuses()),
            plataformasCriticas = plataformaRepository.countByStatus(StatusPlataforma.CRITICO),
            eficienciaMediaGeral = if (producoesMes.isEmpty()) BigDecimal.ZERO else producoesMes
                .fold(BigDecimal.ZERO) { acc, item -> acc + item.eficienciaPercentual }
                .divide(BigDecimal(producoesMes.size), 2, RoundingMode.HALF_UP),
            producaoPorPlataforma = producoesMes
                .groupBy { it.poco.plataforma.nome }
                .map { (nome, itens) -> SerieValorResponse(nome, itens.fold(BigDecimal.ZERO) { acc, item -> acc + item.barrisProduzidos }) },
            producaoPorDia = producoesMes
                .groupBy { it.data }
                .toSortedMap()
                .map { (data, itens) -> SerieValorResponse(data.toString(), itens.fold(BigDecimal.ZERO) { acc, item -> acc + item.barrisProduzidos }) },
            consumoEnergeticoPorPlataforma = consumosMes
                .groupBy { it.plataforma.nome }
                .map { (nome, itens) -> SerieValorResponse(nome, itens.fold(BigDecimal.ZERO) { acc, item -> acc + item.mwhConsumidos }) }
        )
    }

    private fun openStatuses() = listOf(StatusOcorrencia.ABERTA, StatusOcorrencia.EM_ANALISE)
}
