import { useEffect, useState } from 'react'
import type { FormEvent, ReactNode } from 'react'
import { AppLayout } from '../components/AppLayout'
import { ErrorState, LoadingState } from '../components/PageState'
import { StatusBadge } from '../components/StatusBadge'
import { platformService } from '../services/platformService'
import { wellService } from '../services/wellService'
import type { Plataforma, Poco, PocoPayload, StatusPoco } from '../types/petrovision'

const initialForm: PocoPayload = {
  nome: '',
  codigo: '',
  plataformaId: 0,
  status: 'OPERANDO',
  profundidadeMetros: 0,
  dataInicioOperacao: new Date().toISOString().slice(0, 10),
  metaProducaoDiariaBarris: 0,
}

export function WellsPage() {
  const [items, setItems] = useState<Poco[]>([])
  const [platforms, setPlatforms] = useState<Plataforma[]>([])
  const [form, setForm] = useState<PocoPayload>(initialForm)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const load = () => {
    setLoading(true)
    Promise.all([wellService.list(), platformService.list()])
      .then(([wells, platformList]) => {
        setItems(wells)
        setPlatforms(platformList)
        if (!form.plataformaId && platformList[0]) setForm((current) => ({ ...current, plataformaId: platformList[0].id }))
      })
      .catch(() => setError('Nao foi possivel carregar pocos.'))
      .finally(() => setLoading(false))
  }

  // eslint-disable-next-line react-hooks/exhaustive-deps, react-hooks/set-state-in-effect
  useEffect(() => load(), [])

  const submit = async (event: FormEvent) => {
    event.preventDefault()
    try {
      if (editingId) await wellService.update(editingId, form)
      else await wellService.create(form)
      setForm({ ...initialForm, plataformaId: platforms[0]?.id ?? 0 })
      setEditingId(null)
      load()
    } catch {
      setError('Nao foi possivel salvar o poco.')
    }
  }

  const edit = (item: Poco) => {
    setEditingId(item.id)
    setForm({
      nome: item.nome,
      codigo: item.codigo,
      plataformaId: item.plataformaId,
      status: item.status,
      profundidadeMetros: item.profundidadeMetros,
      dataInicioOperacao: item.dataInicioOperacao,
      metaProducaoDiariaBarris: item.metaProducaoDiariaBarris,
    })
  }

  return (
    <AppLayout>
      <div className="space-y-6">
        <Header title="Pocos" subtitle="Controle de pocos e metas de producao." />
        {error && <ErrorState message={error} />}
        <form onSubmit={submit} className="grid gap-3 rounded-lg border border-slate-800 bg-slate-900 p-5 md:grid-cols-4">
          <Input label="Nome" value={form.nome} onChange={(nome) => setForm({ ...form, nome })} />
          <Input label="Codigo" value={form.codigo} onChange={(codigo) => setForm({ ...form, codigo })} />
          <Select label="Plataforma" value={String(form.plataformaId)} options={platforms.map((p) => [String(p.id), p.nome])} onChange={(plataformaId) => setForm({ ...form, plataformaId: Number(plataformaId) })} />
          <Select label="Status" value={form.status} options={['OPERANDO', 'ATENCAO', 'CRITICO', 'PARADO', 'INATIVO'].map((v) => [v, v])} onChange={(status) => setForm({ ...form, status: status as StatusPoco })} />
          <Input label="Profundidade" type="number" value={form.profundidadeMetros} onChange={(value) => setForm({ ...form, profundidadeMetros: Number(value) })} />
          <Input label="Meta diaria" type="number" value={form.metaProducaoDiariaBarris} onChange={(value) => setForm({ ...form, metaProducaoDiariaBarris: Number(value) })} />
          <Input label="Inicio" type="date" value={form.dataInicioOperacao} onChange={(dataInicioOperacao) => setForm({ ...form, dataInicioOperacao })} />
          <button className="rounded-lg bg-cyan-400 px-4 py-3 font-semibold text-slate-950 md:col-span-4">{editingId ? 'Atualizar poco' : 'Criar poco'}</button>
        </form>
        {loading ? <LoadingState /> : (
          <Table headers={['Nome', 'Codigo', 'Plataforma', 'Status', 'Meta', 'Acoes']}>
            {items.map((item) => (
              <tr key={item.id} className="border-t border-slate-800">
                <Td>{item.nome}</Td><Td>{item.codigo}</Td><Td>{item.plataformaNome}</Td><Td><StatusBadge value={item.status} /></Td><Td>{item.metaProducaoDiariaBarris}</Td>
                <Td><Actions onEdit={() => edit(item)} onRemove={async () => { await wellService.remove(item.id); load() }} /></Td>
              </tr>
            ))}
          </Table>
        )}
      </div>
    </AppLayout>
  )
}

function Header({ title, subtitle }: { title: string; subtitle: string }) { return <div><h1 className="text-3xl font-bold text-white">{title}</h1><p className="text-slate-400">{subtitle}</p></div> }
function Input({ label, value, onChange, type = 'text' }: { label: string; value: string | number; onChange: (value: string) => void; type?: string }) { return <label className="grid gap-1 text-sm text-slate-300">{label}<input className="rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-white" type={type} value={value} onChange={(event) => onChange(event.target.value)} required /></label> }
function Select({ label, value, options, onChange }: { label: string; value: string; options: string[][]; onChange: (value: string) => void }) { return <label className="grid gap-1 text-sm text-slate-300">{label}<select className="rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-white" value={value} onChange={(event) => onChange(event.target.value)}>{options.map(([option, labelText]) => <option key={option} value={option}>{labelText}</option>)}</select></label> }
function Table({ headers, children }: { headers: string[]; children: ReactNode }) { return <div className="overflow-x-auto rounded-lg border border-slate-800"><table className="w-full min-w-[850px] bg-slate-900 text-sm"><thead className="bg-slate-950 text-left text-slate-400"><tr>{headers.map((h) => <th key={h} className="px-4 py-3">{h}</th>)}</tr></thead><tbody>{children}</tbody></table></div> }
function Td({ children }: { children: ReactNode }) { return <td className="px-4 py-3 text-slate-200">{children}</td> }
function Actions({ onEdit, onRemove }: { onEdit: () => void; onRemove: () => void }) { return <div className="flex gap-2"><button className="rounded bg-slate-700 px-3 py-1" onClick={onEdit}>Editar</button><button className="rounded bg-red-600 px-3 py-1" onClick={onRemove}>Excluir</button></div> }
