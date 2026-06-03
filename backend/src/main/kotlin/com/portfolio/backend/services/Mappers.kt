package com.portfolio.backend.services

import com.portfolio.backend.dtos.ConsumoEnergeticoResponse
import com.portfolio.backend.dtos.OcorrenciaResponse
import com.portfolio.backend.dtos.PlataformaResponse
import com.portfolio.backend.dtos.PocoResponse
import com.portfolio.backend.dtos.ProducaoDiariaResponse
import com.portfolio.backend.models.entities.ConsumoEnergetico
import com.portfolio.backend.models.entities.OcorrenciaOperacional
import com.portfolio.backend.models.entities.Plataforma
import com.portfolio.backend.models.entities.Poco
import com.portfolio.backend.models.entities.ProducaoDiaria

fun Plataforma.toResponse() = PlataformaResponse(
    id = id!!,
    nome = nome,
    codigo = codigo,
    localizacao = localizacao,
    bacia = bacia,
    tipo = tipo,
    status = status,
    metaProducaoDiariaBarris = metaProducaoDiariaBarris,
    dataInicioOperacao = dataInicioOperacao,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Poco.toResponse() = PocoResponse(
    id = id!!,
    nome = nome,
    codigo = codigo,
    plataformaId = plataforma.id!!,
    plataformaNome = plataforma.nome,
    status = status,
    profundidadeMetros = profundidadeMetros,
    dataInicioOperacao = dataInicioOperacao,
    metaProducaoDiariaBarris = metaProducaoDiariaBarris,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun ProducaoDiaria.toResponse() = ProducaoDiariaResponse(
    id = id!!,
    pocoId = poco.id!!,
    pocoNome = poco.nome,
    plataformaId = poco.plataforma.id!!,
    plataformaNome = poco.plataforma.nome,
    data = data,
    barrisProduzidos = barrisProduzidos,
    gasProduzidoM3 = gasProduzidoM3,
    eficienciaPercentual = eficienciaPercentual,
    observacoes = observacoes,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun ConsumoEnergetico.toResponse() = ConsumoEnergeticoResponse(
    id = id!!,
    plataformaId = plataforma.id!!,
    plataformaNome = plataforma.nome,
    data = data,
    mwhConsumidos = mwhConsumidos,
    fonteEnergia = fonteEnergia,
    observacoes = observacoes,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun OcorrenciaOperacional.toResponse() = OcorrenciaResponse(
    id = id!!,
    plataformaId = plataforma.id!!,
    plataformaNome = plataforma.nome,
    pocoId = poco?.id,
    pocoNome = poco?.nome,
    tipo = tipo,
    severidade = severidade,
    status = status,
    descricao = descricao,
    dataAbertura = dataAbertura,
    dataFechamento = dataFechamento,
    createdAt = createdAt,
    updatedAt = updatedAt
)
