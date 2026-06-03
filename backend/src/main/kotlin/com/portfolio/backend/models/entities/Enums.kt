package com.portfolio.backend.models.entities

enum class StatusPlataforma {
    OPERACIONAL,
    ATENCAO,
    CRITICO,
    MANUTENCAO,
    INATIVO
}

enum class TipoPlataforma {
    FPSO,
    FIXA,
    SEMISSUBMERSIVEL
}

enum class StatusPoco {
    OPERANDO,
    ATENCAO,
    CRITICO,
    PARADO,
    INATIVO
}

enum class TipoOcorrencia {
    PARADA_NAO_PROGRAMADA,
    FALHA_EQUIPAMENTO,
    VAZAMENTO,
    ALARME,
    MANUTENCAO_CORRETIVA,
    OUTRO
}

enum class SeveridadeOcorrencia {
    BAIXA,
    MEDIA,
    ALTA,
    CRITICA
}

enum class StatusOcorrencia {
    ABERTA,
    EM_ANALISE,
    RESOLVIDA,
    CANCELADA
}
