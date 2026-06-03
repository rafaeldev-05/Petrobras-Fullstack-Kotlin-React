type MetricCardProps = {
  label: string
  value: string | number
  detail?: string
}

export function MetricCard({ label, value, detail }: MetricCardProps) {
  return (
    <article className="rounded-lg border border-slate-800 bg-slate-900 p-5">
      <p className="text-sm text-slate-400">{label}</p>
      <strong className="mt-2 block text-3xl font-bold text-white">{value}</strong>
      {detail && <span className="mt-2 block text-xs text-slate-500">{detail}</span>}
    </article>
  )
}
