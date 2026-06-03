package com.portfolio.backend.services

import com.portfolio.backend.models.entities.SeveridadeOcorrencia
import com.portfolio.backend.models.entities.StatusOcorrencia
import com.portfolio.backend.models.entities.StatusPlataforma
import com.portfolio.backend.models.entities.StatusPoco
import com.portfolio.backend.repositories.OcorrenciaOperacionalRepository
import com.portfolio.backend.repositories.PlataformaRepository
import com.portfolio.backend.repositories.PocoRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PlataformaStatusService(
    private val plataformaRepository: PlataformaRepository,
    private val pocoRepository: PocoRepository,
    private val ocorrenciaRepository: OcorrenciaOperacionalRepository
) {

    @Transactional
    fun recalcular(plataformaId: Long) {
        val plataforma = plataformaRepository.findById(plataformaId).orElse(null) ?: return
        val pocos = pocoRepository.findByPlataformaId(plataformaId)
        val ocorrenciasAbertas = ocorrenciaRepository.findByStatusIn(openStatuses())
            .filter { it.plataforma.id == plataformaId }

        plataforma.status = when {
            ocorrenciasAbertas.any { it.severidade == SeveridadeOcorrencia.CRITICA } -> StatusPlataforma.CRITICO
            pocos.any { it.status == StatusPoco.CRITICO } -> StatusPlataforma.CRITICO
            ocorrenciasAbertas.any { it.severidade == SeveridadeOcorrencia.ALTA } -> StatusPlataforma.ATENCAO
            pocos.any { it.status == StatusPoco.ATENCAO } -> StatusPlataforma.ATENCAO
            pocos.isNotEmpty() && pocos.all { it.status == StatusPoco.OPERANDO } -> StatusPlataforma.OPERACIONAL
            else -> plataforma.status
        }

        plataformaRepository.save(plataforma)
    }

    private fun openStatuses() = listOf(StatusOcorrencia.ABERTA, StatusOcorrencia.EM_ANALISE)
}
