import { useEffect, useState } from 'react'
import type { FormEvent, ReactNode } from 'react'
import { AppLayout } from '../components/AppLayout'
import { ErrorState, LoadingState } from '../components/PageState'
import { energyConsumptionService } from '../services/energyConsumptionService'
import { platformService } from '../services/platformService'
import type { ConsumoEnergetico, ConsumoEnergeticoPayload, Plataforma } from '../types/petrovision'

const initialForm: ConsumoEnergeticoPayload = {
  plataformaId: 0,
  data: new Date().toISOString().slice(0, 10),
  mwhConsumidos: 0,
  fonteEnergia: '',
  observacoes: '',
}

export function EnergyPage() {
  const [items, setItems] = useState<ConsumoEnergetico[]>([])
  const [platforms, setPlatforms] = useState<Plataforma[]>([])
  const [form, setForm] = useState<ConsumoEnergeticoPayload>(initialForm)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const load = () => {
    setLoading(true)
    Promise.all([energyConsumptionService.list(), platformService.list()])
      .then(([consumptions, platformList]) => {
        setItems(consumptions)
        setPlatforms(platformList)
        if (!form.plataformaId && platformList[0]) setForm((current) => ({ ...current, plataformaId: platformList[0].id }))
      })
      .catch(() => setError('Nao foi possivel carregar consumos energeticos.'))
      .finally(() => setLoading(false))
  }

  // eslint-disable-next-line react-hooks/exhaustive-deps, react-hooks/set-state-in-effect
  useEffect(() => load(), [])

  const submit = async (event: FormEvent) => {
    event.preventDefault()
    try {
      if (editingId) await energyConsumptionService.update(editingId, form)
      else await energyConsumptionService.create(form)
      setForm({ ...initialForm, plataformaId: platforms[0]?.id ?? 0 })
      setEditingId(null)
      load()
    } catch {
      setError('Nao foi possivel salvar o consumo. Verifique duplicidade de plataforma/data.')
    }
  }

  const edit = (item: ConsumoEnergetico) => {
    setEditingId(item.id)
    setForm({
      plataformaId: item.plataformaId,
      data: item.data,
      mwhConsumidos: item.mwhConsumidos,
      fonteEnergia: item.fonteEnergia,
      observacoes: item.observacoes ?? '',
    })
  }

  return (
    <AppLayout>
      <div className="space-y-6">
        <Header title="Consumo energetico" subtitle="Registro diario de energia por plataforma." />
        {error && <ErrorState message={error} />}
        <form onSubmit={submit} className="grid gap-3 rounded-lg border border-slate-800 bg-slate-900 p-5 md:grid-cols-4">
          <Select label="Plataforma" value={String(form.plataformaId)} options={platforms.map((p) => [String(p.id), p.nome])} onChange={(plataformaId) => setForm({ ...form, plataformaId: Number(plataformaId) })} />
          <Input label="Data" type="date" value={form.data} onChange={(data) => setForm({ ...form, data })} />
          <Input label="MWh" type="number" value={form.mwhConsumidos} onChange={(value) => setForm({ ...form, mwhConsumidos: Number(value) })} />
          <Input label="Fonte" value={form.fonteEnergia} onChange={(fonteEnergia) => setForm({ ...form, fonteEnergia })} />
          <Input label="Observacoes" value={form.observacoes ?? ''} onChange={(observacoes) => setForm({ ...form, observacoes })} />
          <button className="rounded-lg bg-cyan-400 px-4 py-3 font-semibold text-slate-950 md:col-span-4">{editingId ? 'Atualizar consumo' : 'Registrar consumo'}</button>
        </form>
        {loading ? <LoadingState /> : (
          <Table headers={['Data', 'Plataforma', 'MWh', 'Fonte', 'Observacoes', 'Acoes']}>
            {items.map((item) => (
              <tr key={item.id} className="border-t border-slate-800">
                <Td>{item.data}</Td><Td>{item.plataformaNome}</Td><Td>{item.mwhConsumidos}</Td><Td>{item.fonteEnergia}</Td><Td>{item.observacoes}</Td>
                <Td><Actions onEdit={() => edit(item)} onRemove={async () => { await energyConsumptionService.remove(item.id); load() }} /></Td>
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
function Table({ headers, children }: { headers: string[]; children: ReactNode }) { return <div className="overflow-x-auto rounded-lg border border-slate-800"><table className="w-full min-w-[900px] bg-slate-900 text-sm"><thead className="bg-slate-950 text-left text-slate-400"><tr>{headers.map((h) => <th key={h} className="px-4 py-3">{h}</th>)}</tr></thead><tbody>{children}</tbody></table></div> }
function Td({ children }: { children: ReactNode }) { return <td className="px-4 py-3 text-slate-200">{children}</td> }
function Actions({ onEdit, onRemove }: { onEdit: () => void; onRemove: () => void }) { return <div className="flex gap-2"><button className="rounded bg-slate-700 px-3 py-1" onClick={onEdit}>Editar</button><button className="rounded bg-red-600 px-3 py-1" onClick={onRemove}>Excluir</button></div> }
