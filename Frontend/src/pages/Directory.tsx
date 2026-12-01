import { ChefHat, Salad } from 'lucide-react'
import { useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { Carregando, ErroApi, EstadoVazio, Paginacao } from '../components/Ui'
import { ENUMS } from '../data/enums'
import { qs, urlImagem } from '../lib/api'
import type { ChefPerfil, NutricionistaResumo, Pagina } from '../lib/apiTipos'
import { useSeo } from '../lib/seo'
import { useApi } from '../lib/useApi'

const TAMANHO = 12

function Chefs({ esp }: { esp: string }) {
  const [pagina, setPagina] = useState(1)
  const { dados, carregando, erro, lento, recarregar } = useApi<Pagina<ChefPerfil>>(`/chefs${qs({ especializacao: esp, pagina: pagina - 1, tamanho: TAMANHO })}`)
  if (erro) return <ErroApi erro={erro} onTentar={recarregar} />
  if (!dados) return <Carregando lento={lento} texto="Carregando chefs" />
  if (dados.conteudo.length === 0) return <EstadoVazio titulo="Nenhum chef encontrado" texto="Tente outra especialização." />
  return (
    <>
      <div className={`grid gap-6 sm:grid-cols-2 xl:grid-cols-3 2xl:grid-cols-4 transition-opacity ${carregando ? 'opacity-60' : ''}`}>
        {dados.conteudo.map((c) => (
          <article key={c.id} className="professional-card-frame group">
            <div className="professional-card">
              {urlImagem(c.foto) ? (
                <img src={urlImagem(c.foto)} alt="" aria-hidden="true" loading="lazy" className="professional-card-image" />
              ) : (
                <div className="professional-card-placeholder" aria-hidden="true"><ChefHat size={52} /></div>
              )}
              <div className="professional-card-scrim" aria-hidden="true" />
              <div className="professional-card-frost" aria-hidden="true" />
              <div className="professional-card-info">
                <h2 className="font-display text-xl font-bold leading-tight"><Link to={`/chef/${c.id}`} className="hover:text-orange-100">Chef {c.username}</Link></h2>
                {c.especializacao && <p className="mt-1 text-xs font-bold uppercase tracking-wide text-orange-100">{ENUMS.especializacao[c.especializacao]}</p>}
                {c.bio && <p className="mt-2 line-clamp-3 text-sm leading-relaxed text-white/95">{c.bio}</p>}
                {c.idRestaurante && <Link to={`/restaurante/${c.idRestaurante}`} className="mt-3 inline-block text-sm font-semibold text-orange-100 underline decoration-orange-100/60 underline-offset-4">{c.nomeRestaurante}</Link>}
              </div>
            </div>
          </article>
        ))}
      </div>
      <Paginacao pagina={pagina} total={dados.totalPaginas} onMudar={setPagina} />
    </>
  )
}

function Nutricionistas() {
  const [pagina, setPagina] = useState(1)
  const { dados, carregando, erro, lento, recarregar } = useApi<Pagina<NutricionistaResumo>>(`/nutricionistas${qs({ pagina: pagina - 1, tamanho: TAMANHO })}`)
  if (erro) return <ErroApi erro={erro} onTentar={recarregar} />
  if (!dados) return <Carregando lento={lento} texto="Carregando nutricionistas" />
  if (dados.conteudo.length === 0) return <EstadoVazio titulo="Nenhuma nutricionista cadastrada" acao={{ to: '/onboarding', rotulo: 'Criar perfil' }} />
  return (
    <>
      <div className={`grid gap-6 sm:grid-cols-2 xl:grid-cols-3 2xl:grid-cols-4 transition-opacity ${carregando ? 'opacity-60' : ''}`}>
        {dados.conteudo.map((n) => (
          <article key={n.id} className="professional-card-frame group">
            <div className="professional-card">
              {urlImagem(n.foto) ? (
                <img src={urlImagem(n.foto)} alt="" aria-hidden="true" loading="lazy" className="professional-card-image" />
              ) : (
                <div className="professional-card-placeholder" aria-hidden="true"><Salad size={52} /></div>
              )}
              <div className="professional-card-scrim" aria-hidden="true" />
              <div className="professional-card-frost" aria-hidden="true" />
              <div className="professional-card-info">
                <h2 className="font-display text-xl font-bold leading-tight">{n.username}</h2>
                <p className="mt-1 text-xs font-bold uppercase tracking-wide text-orange-100">Nutricionista · {n.crn}</p>
                {n.bio && <p className="mt-2 line-clamp-3 text-sm leading-relaxed text-white/95">{n.bio}</p>}
              </div>
            </div>
          </article>
        ))}
      </div>
      <Paginacao pagina={pagina} total={dados.totalPaginas} onMudar={setPagina} />
    </>
  )
}

export default function Directory() {
  useSeo({ titulo: 'Chefs e nutricionistas', descricao: 'Chefs e nutricionistas cadastrados no GastroMatch.' })
  const [params, setParams] = useSearchParams()
  const aba = params.get('aba') === 'nutricionistas' ? 'nutricionistas' : 'chefs'
  const esp = params.get('especializacao') ?? ''

  return (
    <div className="space-y-6">
      <header className="space-y-2">
        <h1 className="font-display text-5xl font-extrabold uppercase leading-none tracking-tight sm:text-7xl">Profissionais</h1>
        <p className="max-w-2xl text-sm text-ink-soft">Chefs e nutricionistas cadastrados. Restaurantes ficam na <Link to="/restaurantes" className="font-semibold text-terra">lista de restaurantes</Link>.</p>
      </header>

      <div className="flex flex-wrap items-center gap-3">
        <div role="tablist" aria-label="Tipo de profissional" className="inline-flex rounded-full border border-line bg-cream p-1 text-sm font-semibold">
          {([['chefs', 'Chefs', ChefHat], ['nutricionistas', 'Nutricionistas', Salad]] as const).map(([k, rotulo, Icon]) => (
            <button key={k} role="tab" aria-selected={aba === k} onClick={() => setParams(k === 'chefs' ? {} : { aba: k })} className={`inline-flex cursor-pointer items-center gap-2 rounded-full px-4 py-2 transition ${aba === k ? 'bg-terra text-on-accent shadow-soft' : 'text-ink-soft hover:text-terra'}`}><Icon size={15} /> {rotulo}</button>
          ))}
        </div>
        {aba === 'chefs' && (
          <select aria-label="Especialização" className="input !w-auto !rounded-full" value={esp} onChange={(e) => setParams(e.target.value ? { especializacao: e.target.value } : {})}>
            <option value="">Todas as especializações</option>
            {Object.entries(ENUMS.especializacao).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
          </select>
        )}
      </div>

      {aba === 'chefs' ? <Chefs key={esp} esp={esp} /> : <Nutricionistas />}
    </div>
  )
}
