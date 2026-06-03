package com.portfolio.backend.models.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.PrePersist
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

@Entity
@Table(
    name = "consumos_energeticos",
    uniqueConstraints = [UniqueConstraint(name = "uk_consumos_plataforma_data", columnNames = ["plataforma_id", "data"])]
)
class ConsumoEnergetico(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plataforma_id", nullable = false)
    var plataforma: Plataforma = Plataforma(),

    @Column(nullable = false)
    var data: LocalDate = LocalDate.now(),

    @Column(nullable = false, precision = 14, scale = 2)
    var mwhConsumidos: BigDecimal = BigDecimal.ZERO,

    @Column(nullable = false)
    var fonteEnergia: String = "",

    @Column(columnDefinition = "TEXT")
    var observacoes: String? = null,

    @Column(nullable = false, updatable = false)
    var createdAt: Instant = Instant.now(),

    @Column(nullable = false)
    var updatedAt: Instant = Instant.now()
) {
    @PrePersist
    fun prePersist() {
        val now = Instant.now()
        createdAt = now
        updatedAt = now
    }

    @PreUpdate
    fun preUpdate() {
        updatedAt = Instant.now()
    }
}
