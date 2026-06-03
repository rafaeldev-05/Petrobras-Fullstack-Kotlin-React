import type { ReactNode } from 'react'
import { NavLink } from 'react-router-dom'

type AppLayoutProps = {
  children: ReactNode
}

const navItems = [
  { to: '/', label: 'Dashboard' },
  { to: '/plataformas', label: 'Plataformas' },
  { to: '/pocos', label: 'Pocos' },
  { to: '/producoes', label: 'Producao' },
  { to: '/consumos', label: 'Energia' },
  { to: '/ocorrencias', label: 'Ocorrencias' },
]

export function AppLayout({ children }: AppLayoutProps) {
  return (
    <main className="min-h-screen bg-slate-950 text-slate-100">
      <div className="flex min-h-screen flex-col lg:flex-row">
        <aside className="border-b border-slate-800 bg-slate-950/95 px-5 py-5 lg:w-72 lg:border-b-0 lg:border-r">
          <div className="mb-8">
            <p className="text-xs font-semibold uppercase tracking-[0.3em] text-cyan-300">
              PetroVision
            </p>
            <h1 className="mt-2 text-2xl font-bold text-white">Operacoes offshore</h1>
          </div>
          <nav className="grid gap-2">
            {navItems.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                className={({ isActive }) =>
                  `rounded-lg px-4 py-3 text-sm font-medium transition ${
                    isActive
                      ? 'bg-cyan-400 text-slate-950'
                      : 'text-slate-300 hover:bg-slate-900 hover:text-white'
                  }`
                }
              >
                {item.label}
              </NavLink>
            ))}
          </nav>
        </aside>
        <section className="min-w-0 flex-1">
          <header className="border-b border-slate-800 bg-slate-950/70 px-6 py-5 backdrop-blur">
            <div>
              <p className="text-sm text-slate-400">Monitoramento de producao, energia e riscos</p>
              <h2 className="text-xl font-semibold text-white">PetroVision</h2>
            </div>
          </header>
          <div className="px-4 py-6 sm:px-6 lg:px-8">{children}</div>
        </section>
      </div>
    </main>
  )
}
