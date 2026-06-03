package com.portfolio.backend.repositories

import com.portfolio.backend.models.entities.ConsumoEnergetico
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDate

interface ConsumoEnergeticoRepository : JpaRepository<ConsumoEnergetico, Long> {
    fun existsByPlataformaIdAndData(plataformaId: Long, data: LocalDate): Boolean
    fun existsByPlataformaIdAndDataAndIdNot(plataformaId: Long, data: LocalDate, id: Long): Boolean
    fun findByPlataformaIdOrderByDataDesc(plataformaId: Long): List<ConsumoEnergetico>
    fun findByDataBetween(start: LocalDate, end: LocalDate): List<ConsumoEnergetico>
}
