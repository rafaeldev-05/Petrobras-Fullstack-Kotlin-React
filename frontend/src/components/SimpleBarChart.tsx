import type { SerieValor } from '../types/petrovision'

type SimpleBarChartProps = {
  title: string
  data: SerieValor[]
  suffix?: string
}

export function SimpleBarChart({ title, data, suffix = '' }: SimpleBarChartProps) {
  const max = Math.max(...data.map((item) => item.valor), 1)

  return (
    <section className="rounded-lg border border-slate-800 bg-slate-900 p-5">
      <h3 className="mb-4 font-semibold text-white">{title}</h3>
      <div className="space-y-3">
        {data.length === 0 && <p className="text-sm text-slate-400">Sem dados para exibir.</p>}
        {data.map((item) => (
          <div key={item.label}>
            <div className="mb-1 flex justify-between text-xs text-slate-400">
              <span>{item.label}</span>
              <span>
                {Number(item.valor).toLocaleString('pt-BR')} {suffix}
              </span>
            </div>
            <div className="h-2 rounded-full bg-slate-800">
              <div
                className="h-2 rounded-full bg-cyan-400"
                style={{ width: `${Math.max((item.valor / max) * 100, 4)}%` }}
              />
            </div>
          </div>
        ))}
      </div>
    </section>
  )
}
