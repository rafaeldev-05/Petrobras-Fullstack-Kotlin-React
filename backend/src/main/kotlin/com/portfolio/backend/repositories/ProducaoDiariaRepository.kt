package com.portfolio.backend.repositories

import com.portfolio.backend.models.entities.ProducaoDiaria
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDate

interface ProducaoDiariaRepository : JpaRepository<ProducaoDiaria, Long> {
    fun existsByPocoIdAndData(pocoId: Long, data: LocalDate): Boolean
    fun existsByPocoIdAndDataAndIdNot(pocoId: Long, data: LocalDate, id: Long): Boolean
    fun findByPocoIdOrderByDataDesc(pocoId: Long): List<ProducaoDiaria>
    fun findByDataBetween(start: LocalDate, end: LocalDate): List<ProducaoDiaria>
}
