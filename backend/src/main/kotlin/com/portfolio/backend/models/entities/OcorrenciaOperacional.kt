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
import java.time.Instant
import java.time.LocalDateTime

@Entity
@Table(name = "ocorrencias_operacionais")
class OcorrenciaOperacional(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plataforma_id", nullable = false)
    var plataforma: Plataforma = Plataforma(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poco_id")
    var poco: Poco? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var tipo: TipoOcorrencia = TipoOcorrencia.OUTRO,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var severidade: SeveridadeOcorrencia = SeveridadeOcorrencia.BAIXA,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: StatusOcorrencia = StatusOcorrencia.ABERTA,

    @Column(nullable = false, columnDefinition = "TEXT")
    var descricao: String = "",

    @Column(nullable = false)
    var dataAbertura: LocalDateTime = LocalDateTime.now(),

    var dataFechamento: LocalDateTime? = null,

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
