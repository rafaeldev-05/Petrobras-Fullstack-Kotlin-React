package com.portfolio.backend.models.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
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
    name = "pocos",
    uniqueConstraints = [UniqueConstraint(name = "uk_pocos_codigo", columnNames = ["codigo"])]
)
class Poco(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false)
    var nome: String = "",

    @Column(nullable = false)
    var codigo: String = "",

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plataforma_id", nullable = false)
    var plataforma: Plataforma = Plataforma(),

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: StatusPoco = StatusPoco.OPERANDO,

    @Column(nullable = false, precision = 12, scale = 2)
    var profundidadeMetros: BigDecimal = BigDecimal.ZERO,

    @Column(nullable = false)
    var dataInicioOperacao: LocalDate = LocalDate.now(),

    @Column(nullable = false, precision = 14, scale = 2)
    var metaProducaoDiariaBarris: BigDecimal = BigDecimal.ZERO,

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
