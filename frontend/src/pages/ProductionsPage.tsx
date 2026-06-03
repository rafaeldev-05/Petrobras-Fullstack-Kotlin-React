import { useEffect, useState } from 'react'
import type { FormEvent, ReactNode } from 'react'
import { AppLayout } from '../components/AppLayout'
import { ErrorState, LoadingState } from '../components/PageState'
import { productionService } from '../services/productionService'
import { wellService } from '../services/wellService'
import type { Poco, ProducaoDiaria, ProducaoDiariaPayload } from '../types/petrovision'

const initialForm: ProducaoDiariaPayload = {
  pocoId: 0,
  data: new Date().toISOString().slice(0, 10),
  barrisProduzidos: 0,
  gasProduzidoM3: 0,
  observacoes: '',
}

export function ProductionsPage() {
  const [items, setItems] = useState<ProducaoDiaria[]>([])
  const [wells, setWells] = useState<Poco[]>([])
  const [form, setForm] = useState<ProducaoDiariaPayload>(initialForm)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const load = () => {
    setLoading(true)
    Promise.all([productionService.list(), wellService.list()])
      .then(([productions, wellList]) => {
        setItems(productions)
        setWells(wellList)
        if (!form.pocoId && wellList[0]) setForm((current) => ({ ...current, pocoId: wellList[0].id }))
      })
      .catch(() => setError('Nao foi possivel carregar producoes.'))
      .finally(() => setLoading(false))
  }

  // eslint-disable-next-line react-hooks/exhaustive-deps, react-hooks/set-state-in-effect
  useEffect(() => load(), [])

  const submit = async (event: FormEvent) => {
    event.preventDefault()
    try {
      if (editingId) await productionService.update(editingId, form)
      else await productionService.create(form)
      setForm({ ...initialForm, pocoId: wells[0]?.id ?? 0 })
      setEditingId(null)
      load()
    } catch {
      setError('Nao foi possivel salvar a producao. Verifique duplicidade de poco/data.')
    }
  }

  const edit = (item: ProducaoDiaria) => {
    setEditingId(item.id)
    setForm({
      pocoId: item.pocoId,
      data: item.data,
      barrisProduzidos: item.barrisProduzidos,
      gasProduzidoM3: item.gasProduzidoM3,
      observacoes: item.observacoes ?? '',
    })
  }

  return (
    <AppLayout>
      <div className="space-y-6">
        <Header title="Producao diaria" subtitle="Registros de barris, gas e eficiencia calculada." />
        {error && <ErrorState message={error} />}
        <form onSubmit={submit} className="grid gap-3 rounded-lg border border-slate-800 bg-slate-900 p-5 md:grid-cols-4">
          <Select label="Poco" value={String(form.pocoId)} options={wells.map((w) => [String(w.id), `${w.nome} - ${w.plataformaNome}`])} onChange={(pocoId) => setForm({ ...form, pocoId: Number(pocoId) })} />
          <Input label="Data" type="date" value={form.data} onChange={(data) => setForm({ ...form, data })} />
          <Input label="Barris" type="number" value={form.barrisProduzidos} onChange={(value) => setForm({ ...form, barrisProduzidos: Number(value) })} />
          <Input label="Gas m3" type="number" value={form.gasProduzidoM3} onChange={(value) => setForm({ ...form, gasProduzidoM3: Number(value) })} />
          <Input label="Observacoes" value={form.observacoes ?? ''} onChange={(observacoes) => setForm({ ...form, observacoes })} />
          <button className="rounded-lg bg-cyan-400 px-4 py-3 font-semibold text-slate-950 md:col-span-4">{editingId ? 'Atualizar producao' : 'Registrar producao'}</button>
        </form>
        {loading ? <LoadingState /> : (
          <Table headers={['Data', 'Poco', 'Plataforma', 'Barris', 'Gas m3', 'Eficiencia', 'Acoes']}>
            {items.map((item) => (
              <tr key={item.id} className="border-t border-slate-800">
                <Td>{item.data}</Td><Td>{item.pocoNome}</Td><Td>{item.plataformaNome}</Td><Td>{item.barrisProduzidos}</Td><Td>{item.gasProduzidoM3}</Td><Td>{item.eficienciaPercentual}%</Td>
                <Td><Actions onEdit={() => edit(item)} onRemove={async () => { await productionService.remove(item.id); load() }} /></Td>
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
function Table({ headers, children }: { headers: string[]; children: ReactNode }) { return <div className="overflow-x-auto rounded-lg border border-slate-800"><table className="w-full min-w-[950px] bg-slate-900 text-sm"><thead className="bg-slate-950 text-left text-slate-400"><tr>{headers.map((h) => <th key={h} className="px-4 py-3">{h}</th>)}</tr></thead><tbody>{children}</tbody></table></div> }
function Td({ children }: { children: ReactNode }) { return <td className="px-4 py-3 text-slate-200">{children}</td> }
function Actions({ onEdit, onRemove }: { onEdit: () => void; onRemove: () => void }) { return <div className="flex gap-2"><button className="rounded bg-slate-700 px-3 py-1" onClick={onEdit}>Editar</button><button className="rounded bg-red-600 px-3 py-1" onClick={onRemove}>Excluir</button></div> }
