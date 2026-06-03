export type StatusPlataforma =
  | 'OPERACIONAL'
  | 'ATENCAO'
  | 'CRITICO'
  | 'MANUTENCAO'
  | 'INATIVO'

export type TipoPlataforma = 'FPSO' | 'FIXA' | 'SEMISSUBMERSIVEL'
export type StatusPoco = 'OPERANDO' | 'ATENCAO' | 'CRITICO' | 'PARADO' | 'INATIVO'

export type TipoOcorrencia =
  | 'PARADA_NAO_PROGRAMADA'
  | 'FALHA_EQUIPAMENTO'
  | 'VAZAMENTO'
  | 'ALARME'
  | 'MANUTENCAO_CORRETIVA'
  | 'OUTRO'

export type SeveridadeOcorrencia = 'BAIXA' | 'MEDIA' | 'ALTA' | 'CRITICA'
export type StatusOcorrencia = 'ABERTA' | 'EM_ANALISE' | 'RESOLVIDA' | 'CANCELADA'

export type Plataforma = {
  id: number
  nome: string
  codigo: string
  localizacao: string
  bacia: string
  tipo: TipoPlataforma
  status: StatusPlataforma
  metaProducaoDiariaBarris: number
  dataInicioOperacao: string
  createdAt: string
  updatedAt: string
}

export type PlataformaPayload = Omit<Plataforma, 'id' | 'createdAt' | 'updatedAt'>

export type Poco = {
  id: number
  nome: string
  codigo: string
  plataformaId: number
  plataformaNome: string
  status: StatusPoco
  profundidadeMetros: number
  dataInicioOperacao: string
  metaProducaoDiariaBarris: number
  createdAt: string
  updatedAt: string
}

export type PocoPayload = {
  nome: string
  codigo: string
  plataformaId: number
  status: StatusPoco
  profundidadeMetros: number
  dataInicioOperacao: string
  metaProducaoDiariaBarris: number
}

export type ProducaoDiaria = {
  id: number
  pocoId: number
  pocoNome: string
  plataformaId: number
  plataformaNome: string
  data: string
  barrisProduzidos: number
  gasProduzidoM3: number
  eficienciaPercentual: number
  observacoes?: string
  createdAt: string
  updatedAt: string
}

export type ProducaoDiariaPayload = {
  pocoId: number
  data: string
  barrisProduzidos: number
  gasProduzidoM3: number
  observacoes?: string
}

export type ConsumoEnergetico = {
  id: number
  plataformaId: number
  plataformaNome: string
  data: string
  mwhConsumidos: number
  fonteEnergia: string
  observacoes?: string
  createdAt: string
  updatedAt: string
}

export type ConsumoEnergeticoPayload = {
  plataformaId: number
  data: string
  mwhConsumidos: number
  fonteEnergia: string
  observacoes?: string
}

export type Ocorrencia = {
  id: number
  plataformaId: number
  plataformaNome: string
  pocoId?: number
  pocoNome?: string
  tipo: TipoOcorrencia
  severidade: SeveridadeOcorrencia
  status: StatusOcorrencia
  descricao: string
  dataAbertura: string
  dataFechamento?: string
  createdAt: string
  updatedAt: string
}

export type OcorrenciaPayload = {
  plataformaId: number
  pocoId?: number
  tipo: TipoOcorrencia
  severidade: SeveridadeOcorrencia
  status: StatusOcorrencia
  descricao: string
  dataAbertura: string
  dataFechamento?: string
}

export type SerieValor = {
  label: string
  valor: number
}

export type DashboardResumo = {
  totalPlataformas: number
  totalPocos: number
  producaoTotalMes: number
  consumoEnergeticoTotalMes: number
  ocorrenciasAbertas: number
  plataformasCriticas: number
  eficienciaMediaGeral: number
  producaoPorPlataforma: SerieValor[]
  producaoPorDia: SerieValor[]
  consumoEnergeticoPorPlataforma: SerieValor[]
}
