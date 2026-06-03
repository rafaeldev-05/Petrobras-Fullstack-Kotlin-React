package com.portfolio.backend.repositories

import com.portfolio.backend.models.entities.OcorrenciaOperacional
import com.portfolio.backend.models.entities.StatusOcorrencia
import org.springframework.data.jpa.repository.JpaRepository

interface OcorrenciaOperacionalRepository : JpaRepository<OcorrenciaOperacional, Long> {
    fun findByPlataformaIdOrderByDataAberturaDesc(plataformaId: Long): List<OcorrenciaOperacional>
    fun findByStatusIn(status: Collection<StatusOcorrencia>): List<OcorrenciaOperacional>
    fun countByStatusIn(status: Collection<StatusOcorrencia>): Long
}
