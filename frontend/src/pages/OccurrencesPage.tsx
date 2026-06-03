import { useEffect, useMemo, useState } from 'react'
import type { FormEvent, ReactNode } from 'react'
import { AppLayout } from '../components/AppLayout'
import { ErrorState, LoadingState } from '../components/PageState'
import { StatusBadge } from '../components/StatusBadge'
import { occurrenceService } from '../services/occurrenceService'
import { platformService } from '../services/platformService'
import { wellService } from '../services/wellService'
import type {
  Ocorrencia,
  OcorrenciaPayload,
  Plataforma,
  Poco,
  SeveridadeOcorrencia,
  StatusOcorrencia,
  TipoOcorrencia,
} from '../types/petrovision'

const nowLocal = () => new Date().toISOString().slice(0, 16)

const initialForm: OcorrenciaPayload = {
  plataformaId: 0,
  pocoId: undefined,
  tipo: 'ALARME',
  severidade: 'MEDIA',
  status: 'ABERTA',
  descricao: '',
  dataAbertura: nowLocal(),
  dataFechamento: undefined,
}

export function OccurrencesPage() {
  const [items, setItems] = useState<Ocorrencia[]>([])
  const [platforms, setPlatforms] = useState<Plataforma[]>([])
  const [wells, setWells] = useState<Poco[]>([])
  const [form, setForm] = useState<OcorrenciaPayload>(initialForm)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [statusFilter, setStatusFilter] = useState('')
  const [severityFilter, setSeverityFilter] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const load = () => {
    setLoading(true)
    Promise.all([occurrenceService.list(), platformService.list(), wellService.list()])
      .then(([occurrences, platformList, wellList]) => {
        setItems(occurrences)
        setPlatforms(platformList)
        setWells(wellList)
        if (!form.plataformaId && platformList[0]) setForm((current) => ({ ...current, plataformaId: platformList[0].id }))
      })
      .catch(() => setError('Nao foi possivel carregar ocorrencias.'))
      .finally(() => setLoading(false))
  }

  // eslint-disable-next-line react-hooks/exhaustive-deps, react-hooks/set-state-in-effect
  useEffect(() => load(), [])

  const filteredItems = useMemo(
    () =>
      items.filter(
        (item) =>
          (!statusFilter || item.status === statusFilter) &&
          (!severityFilter || item.severidade === severityFilter),
      ),
    [items, statusFilter, severityFilter],
  )

  const submit = async (event: FormEvent) => {
    event.preventDefault()
    try {
      const payload = { ...form, pocoId: form.pocoId || undefined, dataFechamento: form.dataFechamento || undefined }
      if (editingId) await occurrenceService.update(editingId, payload)
      else await occurrenceService.create(payload)
      setForm({ ...initialForm, plataformaId: platforms[0]?.id ?? 0 })
      setEditingId(null)
      load()
    } catch {
      setError('Nao foi possivel salvar a ocorrencia.')
    }
  }

  const edit = (item: Ocorrencia) => {
    setEditingId(item.id)
    setForm({
      plataformaId: item.plataformaId,
      pocoId: item.pocoId,
      tipo: item.tipo,
      severidade: item.severidade,
      status: item.status,
      descricao: item.descricao,
      dataAbertura: item.dataAbertura.slice(0, 16),
      dataFechamento: item.dataFechamento?.slice(0, 16),
    })
  }

  return (
    <AppLayout>
      <div className="space-y-6">
        <Header title="Ocorrencias" subtitle="Registro, analise e fechamento de eventos operacionais." />
        {error && <ErrorState message={error} />}
        <form onSubmit={submit} className="grid gap-3 rounded-lg border border-slate-800 bg-slate-900 p-5 md:grid-cols-4">
          <Select label="Plataforma" value={String(form.plataformaId)} options={platforms.map((p) => [String(p.id), p.nome])} onChange={(plataformaId) => setForm({ ...form, plataformaId: Number(plataformaId) })} />
          <Select label="Poco opcional" value={String(form.pocoId ?? '')} options={[['', 'Sem poco'], ...wells.map((w) => [String(w.id), w.nome])]} onChange={(pocoId) => setForm({ ...form, pocoId: pocoId ? Number(pocoId) : undefined })} />
          <Select label="Tipo" value={form.tipo} options={['PARADA_NAO_PROGRAMADA', 'FALHA_EQUIPAMENTO', 'VAZAMENTO', 'ALARME', 'MANUTENCAO_CORRETIVA', 'OUTRO'].map((v) => [v, v])} onChange={(tipo) => setForm({ ...form, tipo: tipo as TipoOcorrencia })} />
          <Select label="Severidade" value={form.severidade} options={['BAIXA', 'MEDIA', 'ALTA', 'CRITICA'].map((v) => [v, v])} onChange={(severidade) => setForm({ ...form, severidade: severidade as SeveridadeOcorrencia })} />
          <Select label="Status" value={form.status} options={['ABERTA', 'EM_ANALISE', 'RESOLVIDA', 'CANCELADA'].map((v) => [v, v])} onChange={(status) => setForm({ ...form, status: status as StatusOcorrencia })} />
          <Input label="Abertura" type="datetime-local" value={form.dataAbertura} onChange={(dataAbertura) => setForm({ ...form, dataAbertura })} />
          <Input label="Fechamento" type="datetime-local" value={form.dataFechamento ?? ''} onChange={(dataFechamento) => setForm({ ...form, dataFechamento })} required={false} />
          <Input label="Descricao" value={form.descricao} onChange={(descricao) => setForm({ ...form, descricao })} />
          <button className="rounded-lg bg-cyan-400 px-4 py-3 font-semibold text-slate-950 md:col-span-4">{editingId ? 'Atualizar ocorrencia' : 'Criar ocorrencia'}</button>
        </form>
        <div className="flex flex-wrap gap-3">
          <Filter label="Status" value={statusFilter} values={['', 'ABERTA', 'EM_ANALISE', 'RESOLVIDA', 'CANCELADA']} onChange={setStatusFilter} />
          <Filter label="Severidade" value={severityFilter} values={['', 'BAIXA', 'MEDIA', 'ALTA', 'CRITICA']} onChange={setSeverityFilter} />
        </div>
        {loading ? <LoadingState /> : (
          <Table headers={['Abertura', 'Plataforma', 'Poco', 'Tipo', 'Severidade', 'Status', 'Acoes']}>
            {filteredItems.map((item) => (
              <tr key={item.id} className="border-t border-slate-800">
                <Td>{item.dataAbertura.slice(0, 16).replace('T', ' ')}</Td><Td>{item.plataformaNome}</Td><Td>{item.pocoNome ?? '-'}</Td><Td>{item.tipo}</Td><Td><StatusBadge value={item.severidade} /></Td><Td><StatusBadge value={item.status} /></Td>
                <Td><div className="flex flex-wrap gap-2"><button className="rounded bg-slate-700 px-3 py-1" onClick={() => edit(item)}>Editar</button><button className="rounded bg-emerald-700 px-3 py-1" onClick={async () => { await occurrenceService.close(item.id, nowLocal()); load() }}>Fechar</button><button className="rounded bg-red-600 px-3 py-1" onClick={async () => { await occurrenceService.remove(item.id); load() }}>Excluir</button></div></Td>
              </tr>
            ))}
          </Table>
        )}
      </div>
    </AppLayout>
  )
}

function Header({ title, subtitle }: { title: string; subtitle: string }) { return <div><h1 className="text-3xl font-bold text-white">{title}</h1><p className="text-slate-400">{subtitle}</p></div> }
function Input({ label, value, onChange, type = 'text', required = true }: { label: string; value: string | number; onChange: (value: string) => void; type?: string; required?: boolean }) { return <label className="grid gap-1 text-sm text-slate-300">{label}<input className="rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-white" type={type} value={value} onChange={(event) => onChange(event.target.value)} required={required} /></label> }
function Select({ label, value, options, onChange }: { label: string; value: string; options: string[][]; onChange: (value: string) => void }) { return <label className="grid gap-1 text-sm text-slate-300">{label}<select className="rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-white" value={value} onChange={(event) => onChange(event.target.value)}>{options.map(([option, labelText]) => <option key={option || 'empty'} value={option}>{labelText}</option>)}</select></label> }
function Filter({ label, value, values, onChange }: { label: string; value: string; values: string[]; onChange: (value: string) => void }) { return <label className="text-sm text-slate-300">{label}<select className="ml-2 rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-white" value={value} onChange={(event) => onChange(event.target.value)}>{values.map((item) => <option key={item || 'todos'} value={item}>{item || 'Todos'}</option>)}</select></label> }
function Table({ headers, children }: { headers: string[]; children: ReactNode }) { return <div className="overflow-x-auto rounded-lg border border-slate-800"><table className="w-full min-w-[1050px] bg-slate-900 text-sm"><thead className="bg-slate-950 text-left text-slate-400"><tr>{headers.map((h) => <th key={h} className="px-4 py-3">{h}</th>)}</tr></thead><tbody>{children}</tbody></table></div> }
function Td({ children }: { children: ReactNode }) { return <td className="px-4 py-3 text-slate-200">{children}</td> }
