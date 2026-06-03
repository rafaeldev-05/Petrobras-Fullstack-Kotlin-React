package com.portfolio.backend.repositories

import com.portfolio.backend.models.entities.Poco
import org.springframework.data.jpa.repository.JpaRepository

interface PocoRepository : JpaRepository<Poco, Long> {
    fun existsByCodigo(codigo: String): Boolean
    fun findByPlataformaId(plataformaId: Long): List<Poco>
    fun countByPlataformaId(plataformaId: Long): Long
}
