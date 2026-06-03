package com.portfolio.backend.dtos

import com.portfolio.backend.models.entities.SeveridadeOcorrencia
import com.portfolio.backend.models.entities.StatusOcorrencia
import com.portfolio.backend.models.entities.StatusPlataforma
import com.portfolio.backend.models.entities.StatusPoco
import com.portfolio.backend.models.entities.TipoOcorrencia
import com.portfolio.backend.models.entities.TipoPlataforma
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime

data class PlataformaRequest(
    @field:NotBlank val nome: String,
    @field:NotBlank val codigo: String,
    @field:NotBlank val localizacao: String,
    @field:NotBlank val bacia: String,
    @field:NotNull val tipo: TipoPlataforma,
    val status: StatusPlataforma = StatusPlataforma.OPERACIONAL,
    @field:DecimalMin("0.01") val metaProducaoDiariaBarris: BigDecimal,
    @field:NotNull val dataInicioOperacao: LocalDate
)

data class PlataformaResponse(
    val id: Long,
    val nome: String,
    val codigo: String,
    val localizacao: String,
    val bacia: String,
    val tipo: TipoPlataforma,
    val status: StatusPlataforma,
    val metaProducaoDiariaBarris: BigDecimal,
    val dataInicioOperacao: LocalDate,
    val createdAt: Instant,
    val updatedAt: Instant
)

data class PocoRequest(
    @field:NotBlank val nome: String,
    @field:NotBlank val codigo: String,
    @field:NotNull val plataformaId: Long,
    val status: StatusPoco = StatusPoco.OPERANDO,
    @field:Positive val profundidadeMetros: BigDecimal,
    @field:NotNull val dataInicioOperacao: LocalDate,
    @field:DecimalMin("0.01") val metaProducaoDiariaBarris: BigDecimal
)

data class PocoResponse(
    val id: Long,
    val nome: String,
    val codigo: String,
    val plataformaId: Long,
    val plataformaNome: String,
    val status: StatusPoco,
    val profundidadeMetros: BigDecimal,
    val dataInicioOperacao: LocalDate,
    val metaProducaoDiariaBarris: BigDecimal,
    val createdAt: Instant,
    val updatedAt: Instant
)

data class ProducaoDiariaRequest(
    @field:NotNull val pocoId: Long,
    @field:NotNull val data: LocalDate,
    @field:DecimalMin("0.00") val barrisProduzidos: BigDecimal,
    @field:DecimalMin("0.00") val gasProduzidoM3: BigDecimal,
    val observacoes: String? = null
)

data class ProducaoDiariaResponse(
    val id: Long,
    val pocoId: Long,
    val pocoNome: String,
    val plataformaId: Long,
    val plataformaNome: String,
    val data: LocalDate,
    val barrisProduzidos: BigDecimal,
    val gasProduzidoM3: BigDecimal,
    val eficienciaPercentual: BigDecimal,
    val observacoes: String?,
    val createdAt: Instant,
    val updatedAt: Instant
)

data class ConsumoEnergeticoRequest(
    @field:NotNull val plataformaId: Long,
    @field:NotNull val data: LocalDate,
    @field:DecimalMin("0.00") val mwhConsumidos: BigDecimal,
    @field:NotBlank val fonteEnergia: String,
    val observacoes: String? = null
)

data class ConsumoEnergeticoResponse(
    val id: Long,
    val plataformaId: Long,
    val plataformaNome: String,
    val data: LocalDate,
    val mwhConsumidos: BigDecimal,
    val fonteEnergia: String,
    val observacoes: String?,
    val createdAt: Instant,
    val updatedAt: Instant
)

data class OcorrenciaRequest(
    @field:NotNull val plataformaId: Long,
    val pocoId: Long? = null,
    @field:NotNull val tipo: TipoOcorrencia,
    @field:NotNull val severidade: SeveridadeOcorrencia,
    val status: StatusOcorrencia = StatusOcorrencia.ABERTA,
    @field:NotBlank val descricao: String,
    @field:NotNull val dataAbertura: LocalDateTime,
    val dataFechamento: LocalDateTime? = null
)

data class FecharOcorrenciaRequest(
    @field:NotNull val dataFechamento: LocalDateTime
)

data class OcorrenciaResponse(
    val id: Long,
    val plataformaId: Long,
    val plataformaNome: String,
    val pocoId: Long?,
    val pocoNome: String?,
    val tipo: TipoOcorrencia,
    val severidade: SeveridadeOcorrencia,
    val status: StatusOcorrencia,
    val descricao: String,
    val dataAbertura: LocalDateTime,
    val dataFechamento: LocalDateTime?,
    val createdAt: Instant,
    val updatedAt: Instant
)

data class SerieValorResponse(
    val label: String,
    val valor: BigDecimal
)

data class DashboardResumoResponse(
    val totalPlataformas: Long,
    val totalPocos: Long,
    val producaoTotalMes: BigDecimal,
    val consumoEnergeticoTotalMes: BigDecimal,
    val ocorrenciasAbertas: Long,
    val plataformasCriticas: Long,
    val eficienciaMediaGeral: BigDecimal,
    val producaoPorPlataforma: List<SerieValorResponse>,
    val producaoPorDia: List<SerieValorResponse>,
    val consumoEnergeticoPorPlataforma: List<SerieValorResponse>
)
