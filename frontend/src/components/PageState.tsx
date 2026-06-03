export function LoadingState() {
  return <div className="rounded-lg border border-slate-800 bg-slate-900 p-5 text-slate-300">Carregando...</div>
}

export function ErrorState({ message }: { message: string }) {
  return (
    <div className="rounded-lg border border-red-500/40 bg-red-500/10 p-5 text-red-100">
      {message}
    </div>
  )
}
