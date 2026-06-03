package com.portfolio.backend.repositories

import com.portfolio.backend.models.entities.Plataforma
import com.portfolio.backend.models.entities.StatusPlataforma
import org.springframework.data.jpa.repository.JpaRepository

interface PlataformaRepository : JpaRepository<Plataforma, Long> {
    fun existsByCodigo(codigo: String): Boolean
    fun countByStatus(status: StatusPlataforma): Long
}
