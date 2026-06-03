type StatusBadgeProps = {
  value: string
}

export function StatusBadge({ value }: StatusBadgeProps) {
  const tone = value.includes('CRITIC')
    ? 'border-red-500/40 bg-red-500/10 text-red-200'
    : value.includes('ATENCAO') || value.includes('ANALISE') || value.includes('ALTA')
      ? 'border-amber-500/40 bg-amber-500/10 text-amber-200'
      : value.includes('RESOLVIDA') || value.includes('OPER')
        ? 'border-emerald-500/40 bg-emerald-500/10 text-emerald-200'
        : 'border-slate-500/40 bg-slate-500/10 text-slate-200'

  return (
    <span className={`inline-flex rounded-full border px-2.5 py-1 text-xs font-semibold ${tone}`}>
      {value}
    </span>
  )
}
