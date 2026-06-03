import { useEffect, useState } from 'react'
import type { FormEvent, ReactNode } from 'react'
import { AppLayout } from '../components/AppLayout'
import { ErrorState, LoadingState } from '../components/PageState'
import { StatusBadge } from '../components/StatusBadge'
import { platformService } from '../services/platformService'
import type { Plataforma, PlataformaPayload, StatusPlataforma, TipoPlataforma } from '../types/petrovision'

const initialForm: PlataformaPayload = {
  nome: '',
  codigo: '',
  localizacao: '',
  bacia: '',
  tipo: 'FPSO',
  status: 'OPERACIONAL',
  metaProducaoDiariaBarris: 0,
  dataInicioOperacao: new Date().toISOString().slice(0, 10),
}

export function PlatformsPage() {
  const [items, setItems] = useState<Plataforma[]>([])
  const [form, setForm] = useState<PlataformaPayload>(initialForm)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const load = () => {
    setLoading(true)
    platformService
      .list()
      .then(setItems)
      .catch(() => setError('Nao foi possivel carregar plataformas.'))
      .finally(() => setLoading(false))
  }

  // eslint-disable-next-line react-hooks/set-state-in-effect
  useEffect(() => load(), [])

  const submit = async (event: FormEvent) => {
    event.preventDefault()
    setError('')
    try {
      if (editingId) await platformService.update(editingId, form)
      else await platformService.create(form)
      setForm(initialForm)
      setEditingId(null)
      load()
    } catch {
      setError('Nao foi possivel salvar a plataforma.')
    }
  }

  const edit = (item: Plataforma) => {
    setEditingId(item.id)
    setForm({
      nome: item.nome,
      codigo: item.codigo,
      localizacao: item.localizacao,
      bacia: item.bacia,
      tipo: item.tipo,
      status: item.status,
      metaProducaoDiariaBarris: item.metaProducaoDiariaBarris,
      dataInicioOperacao: item.dataInicioOperacao,
    })
  }

  const remove = async (id: number) => {
    await platformService.remove(id)
    load()
  }

  return (
    <AppLayout>
      <div className="space-y-6">
        <Header title="Plataformas" subtitle="Cadastro e status operacional das unidades." />
        {error && <ErrorState message={error} />}
        <form onSubmit={submit} className="grid gap-3 rounded-lg border border-slate-800 bg-slate-900 p-5 md:grid-cols-4">
          <Input label="Nome" value={form.nome} onChange={(nome) => setForm({ ...form, nome })} />
          <Input label="Codigo" value={form.codigo} onChange={(codigo) => setForm({ ...form, codigo })} />
          <Input label="Localizacao" value={form.localizacao} onChange={(localizacao) => setForm({ ...form, localizacao })} />
          <Input label="Bacia" value={form.bacia} onChange={(bacia) => setForm({ ...form, bacia })} />
          <Select label="Tipo" value={form.tipo} options={['FPSO', 'FIXA', 'SEMISSUBMERSIVEL']} onChange={(tipo) => setForm({ ...form, tipo: tipo as TipoPlataforma })} />
          <Select label="Status" value={form.status} options={['OPERACIONAL', 'ATENCAO', 'CRITICO', 'MANUTENCAO', 'INATIVO']} onChange={(status) => setForm({ ...form, status: status as StatusPlataforma })} />
          <Input label="Meta diaria" type="number" value={form.metaProducaoDiariaBarris} onChange={(value) => setForm({ ...form, metaProducaoDiariaBarris: Number(value) })} />
          <Input label="Inicio" type="date" value={form.dataInicioOperacao} onChange={(dataInicioOperacao) => setForm({ ...form, dataInicioOperacao })} />
          <button className="rounded-lg bg-cyan-400 px-4 py-3 font-semibold text-slate-950 md:col-span-4">
            {editingId ? 'Atualizar plataforma' : 'Criar plataforma'}
          </button>
        </form>
        {loading ? <LoadingState /> : (
          <div className="overflow-x-auto rounded-lg border border-slate-800">
            <table className="w-full min-w-[900px] bg-slate-900 text-sm">
              <thead className="bg-slate-950 text-left text-slate-400">
                <tr><Th>Nome</Th><Th>Codigo</Th><Th>Bacia</Th><Th>Tipo</Th><Th>Status</Th><Th>Meta</Th><Th>Acoes</Th></tr>
              </thead>
              <tbody>
                {items.map((item) => (
                  <tr key={item.id} className="border-t border-slate-800">
                    <Td>{item.nome}</Td><Td>{item.codigo}</Td><Td>{item.bacia}</Td><Td>{item.tipo}</Td><Td><StatusBadge value={item.status} /></Td><Td>{item.metaProducaoDiariaBarris}</Td>
                    <Td><Actions onEdit={() => edit(item)} onRemove={() => remove(item.id)} /></Td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </AppLayout>
  )
}

function Header({ title, subtitle }: { title: string; subtitle: string }) {
  return <div><h1 className="text-3xl font-bold text-white">{title}</h1><p className="text-slate-400">{subtitle}</p></div>
}

function Input({ label, value, onChange, type = 'text' }: { label: string; value: string | number; onChange: (value: string) => void; type?: string }) {
  return <label className="grid gap-1 text-sm text-slate-300">{label}<input className="rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-white" type={type} value={value} onChange={(event) => onChange(event.target.value)} required /></label>
}

function Select({ label, value, options, onChange }: { label: string; value: string; options: string[]; onChange: (value: string) => void }) {
  return <label className="grid gap-1 text-sm text-slate-300">{label}<select className="rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-white" value={value} onChange={(event) => onChange(event.target.value)}>{options.map((option) => <option key={option}>{option}</option>)}</select></label>
}

function Th({ children }: { children: ReactNode }) { return <th className="px-4 py-3 font-semibold">{children}</th> }
function Td({ children }: { children: ReactNode }) { return <td className="px-4 py-3 text-slate-200">{children}</td> }
function Actions({ onEdit, onRemove }: { onEdit: () => void; onRemove: () => void }) {
  return <div className="flex gap-2"><button className="rounded bg-slate-700 px-3 py-1" onClick={onEdit}>Editar</button><button className="rounded bg-red-600 px-3 py-1" onClick={onRemove}>Excluir</button></div>
}
