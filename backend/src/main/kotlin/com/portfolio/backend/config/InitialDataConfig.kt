package com.portfolio.backend.config

import com.portfolio.backend.dtos.ConsumoEnergeticoRequest
import com.portfolio.backend.dtos.OcorrenciaRequest
import com.portfolio.backend.dtos.PlataformaRequest
import com.portfolio.backend.dtos.PocoRequest
import com.portfolio.backend.dtos.ProducaoDiariaRequest
import com.portfolio.backend.models.entities.SeveridadeOcorrencia
import com.portfolio.backend.models.entities.StatusOcorrencia
import com.portfolio.backend.models.entities.StatusPlataforma
import com.portfolio.backend.models.entities.StatusPoco
import com.portfolio.backend.models.entities.TipoOcorrencia
import com.portfolio.backend.models.entities.TipoPlataforma
import com.portfolio.backend.repositories.PlataformaRepository
import com.portfolio.backend.services.ConsumoEnergeticoService
import com.portfolio.backend.services.OcorrenciaOperacionalService
import com.portfolio.backend.services.PlataformaService
import com.portfolio.backend.services.PocoService
import com.portfolio.backend.services.ProducaoDiariaService
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Configuration
class InitialDataConfig {

    @Bean
    fun seedPetroVisionData(
        plataformaRepository: PlataformaRepository,
        plataformaService: PlataformaService,
        pocoService: PocoService,
        producaoService: ProducaoDiariaService,
        consumoService: ConsumoEnergeticoService,
        ocorrenciaService: OcorrenciaOperacionalService
    ) = CommandLineRunner {
        if (plataformaRepository.count() > 0) return@CommandLineRunner

        val plataforma = plataformaService.criar(
            PlataformaRequest(
                nome = "PetroVision Alpha",
                codigo = "PV-ALPHA",
                localizacao = "Litoral Sudeste",
                bacia = "Bacia de Santos",
                tipo = TipoPlataforma.FPSO,
                status = StatusPlataforma.OPERACIONAL,
                metaProducaoDiariaBarris = BigDecimal("52000"),
                dataInicioOperacao = LocalDate.now().minusYears(4)
            )
        )

        val poco = pocoService.criar(
            PocoRequest(
                nome = "Poco Alpha-01",
                codigo = "PA-01",
                plataformaId = plataforma.id,
                status = StatusPoco.OPERANDO,
                profundidadeMetros = BigDecimal("5300"),
                dataInicioOperacao = LocalDate.now().minusYears(3),
                metaProducaoDiariaBarris = BigDecimal("18000")
            )
        )

        producaoService.criar(
            ProducaoDiariaRequest(
                pocoId = poco.id,
                data = LocalDate.now(),
                barrisProduzidos = BigDecimal("17100"),
                gasProduzidoM3 = BigDecimal("820000"),
                observacoes = "Registro inicial de demonstracao."
            )
        )

        consumoService.criar(
            ConsumoEnergeticoRequest(
                plataformaId = plataforma.id,
                data = LocalDate.now(),
                mwhConsumidos = BigDecimal("148.6"),
                fonteEnergia = "Turbina a gas",
                observacoes = "Carga operacional estavel."
            )
        )

        ocorrenciaService.criar(
            OcorrenciaRequest(
                plataformaId = plataforma.id,
                pocoId = poco.id,
                tipo = TipoOcorrencia.ALARME,
                severidade = SeveridadeOcorrencia.MEDIA,
                status = StatusOcorrencia.EM_ANALISE,
                descricao = "Alarme intermitente em sensor de pressao.",
                dataAbertura = LocalDateTime.now().minusHours(6)
            )
        )
    }
}
