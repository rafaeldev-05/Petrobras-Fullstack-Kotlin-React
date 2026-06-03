import { useEffect, useState } from 'react'
import { AppLayout } from '../components/AppLayout'
import { ErrorState, LoadingState } from '../components/PageState'
import { MetricCard } from '../components/MetricCard'
import { SimpleBarChart } from '../components/SimpleBarChart'
import { dashboardService } from '../services/dashboardService'
import type { DashboardResumo } from '../types/petrovision'

export function HomePage() {
  const [data, setData] = useState<DashboardResumo | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    dashboardService
      .resumo()
      .then(setData)
      .catch(() => setError('Nao foi possivel carregar o dashboard. Verifique se a API esta rodando.'))
      .finally(() => setLoading(false))
  }, [])

  return (
    <AppLayout>
      <div className="space-y-6">
        <div>
          <p className="text-sm font-semibold uppercase tracking-[0.25em] text-cyan-300">
            Dashboard operacional
          </p>
          <h1 className="mt-2 text-3xl font-bold text-white">Visao geral da producao</h1>
        </div>

        {loading && <LoadingState />}
        {error && <ErrorState message={error} />}

        {data && (
          <>
            <section className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
              <MetricCard label="Plataformas" value={data.totalPlataformas} />
              <MetricCard label="Pocos" value={data.totalPocos} />
              <MetricCard
                label="Producao do mes"
                value={data.producaoTotalMes.toLocaleString('pt-BR')}
                detail="barris"
              />
              <MetricCard
                label="Consumo do mes"
                value={data.consumoEnergeticoTotalMes.toLocaleString('pt-BR')}
                detail="MWh"
              />
              <MetricCard label="Ocorrencias abertas" value={data.ocorrenciasAbertas} />
              <MetricCard label="Plataformas criticas" value={data.plataformasCriticas} />
              <MetricCard
                label="Eficiencia media"
                value={`${data.eficienciaMediaGeral.toLocaleString('pt-BR')}%`}
              />
            </section>

            <section className="grid gap-4 xl:grid-cols-3">
              <SimpleBarChart
                title="Producao por plataforma"
                data={data.producaoPorPlataforma}
                suffix="barris"
              />
              <SimpleBarChart title="Producao por dia" data={data.producaoPorDia} suffix="barris" />
              <SimpleBarChart
                title="Consumo por plataforma"
                data={data.consumoEnergeticoPorPlataforma}
                suffix="MWh"
              />
            </section>
          </>
        )}
      </div>
    </AppLayout>
  )
}
