import type { PointerEvent as ReactPointerEvent } from 'react'
import { useEffect, useRef, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import CardRestaurante from '../components/CardRestaurante'
import ChefResponsavelRestaurante from '../components/ChefResponsavelRestaurante'
import { Carregando, ErroApi, EstadoVazio, Paginacao } from '../components/Ui'
import { qs } from '../lib/api'
import type { ChefPerfil, ChefResumo, Pagina, RestauranteResumo } from '../lib/apiTipos'
import { useSeo } from '../lib/seo'
import { useApi } from '../lib/useApi'

const TAMANHO = 12
const CAMPOS = [['texto', 'Nome ou descrição'], ['cidade', 'Cidade'], ['estado', 'Estado'], ['bairro', 'Bairro']] as const

function RestauranteComChef({ restaurante, chef }: { restaurante: RestauranteResumo; chef?: ChefResumo }) {
  const [chefVisivel, setChefVisivel] = useState(false)
  const timer = useRef<number | null>(null)

  const cancelarTimer = () => {
    if (timer.current !== null) {
      window.clearTimeout(timer.current)
      timer.current = null
    }
  }

  const iniciarTimer = () => {
    cancelarTimer()
    setChefVisivel(false)
    timer.current = window.setTimeout(() => {
      timer.current = null
      setChefVisivel(true)
    }, 5000)
  }

  const entrarNoCard = (event: ReactPointerEvent<HTMLDivElement>) => {
    if (event.pointerType === 'touch') {
      cancelarTimer()
      setChefVisivel(true)
      return
    }
    iniciarTimer()
  }

  const moverNoCard = (event: ReactPointerEvent<HTMLDivElement>) => {
    if (event.pointerType === 'mouse' && !chefVisivel) iniciarTimer()
  }

  const sairDoCard = (event: ReactPointerEvent<HTMLDivElement>) => {
    if (event.pointerType === 'touch') return
    cancelarTimer()
    setChefVisivel(false)
  }

  useEffect(() => () => {
    if (timer.current !== null) window.clearTimeout(timer.current)
  }, [])

  return (
    <div
      className="relative"
      onPointerEnter={entrarNoCard}
      onPointerMove={moverNoCard}
      onPointerLeave={sairDoCard}
      onFocusCapture={() => setChefVisivel(true)}
      onBlurCapture={(event) => {
        if (!event.currentTarget.contains(event.relatedTarget as Node | null)) setChefVisivel(false)
      }}
    >
      <CardRestaurante restaurante={restaurante} variante="carrossel" gradienteLaranja />
      <div
        aria-hidden={!chefVisivel}
        className={`absolute right-4 top-1/2 z-20 w-[min(17rem,calc(100%-2rem))] -translate-y-1/2 transition-all duration-500 ${chefVisivel ? 'scale-100 opacity-100' : 'pointer-events-none scale-95 opacity-0'}`}
      >
        <ChefResponsavelRestaurante chef={chef} ativo={chefVisivel} />
      </div>
    </div>
  )
}

export default function Restaurantes() {
  useSeo({ titulo: 'Restaurantes', descricao: 'Restaurantes cadastrados no GastroMatch, com filtro por cidade, estado e bairro.' })
  const [params, setParams] = useSearchParams()
  const pagina = Math.max(1, Number(params.get('pagina')) || 1)
  const [local, setLocal] = useState<Record<string, string>>(() => Object.fromEntries(CAMPOS.map(([k]) => [k, params.get(k) ?? ''])))

  // filtros com debounce: a URL (e a consulta) só muda depois de parar de digitar
  useEffect(() => {
    const t = setTimeout(() => {
      const p = new URLSearchParams(params)
      let mudou = false
      for (const [k] of CAMPOS) { const v = local[k].trim(); if ((p.get(k) ?? '') !== v) { mudou = true; if (v) p.set(k, v); else p.delete(k) } }
      if (mudou) { p.delete('pagina'); setParams(p) }
    }, 400)
    return () => clearTimeout(t)
  }, [local]) // eslint-disable-line react-hooks/exhaustive-deps

  const { dados, carregando, erro, lento, recarregar } = useApi<Pagina<RestauranteResumo>>(
    `/restaurantes${qs({ texto: params.get('texto'), cidade: params.get('cidade'), estado: params.get('estado'), bairro: params.get('bairro'), pagina: pagina - 1, tamanho: TAMANHO })}`,
  )
  // Fallback do diretório público caso o endpoint de restaurantes ainda não inclua `chefs`.
  const chefs = useApi<Pagina<ChefPerfil>>('/chefs?tamanho=50')
  const filtrando = CAMPOS.some(([k]) => params.get(k))

  return (
    <div className="space-y-8">
      <header className="space-y-3">
        <h1 className="font-display text-5xl font-extrabold uppercase leading-none tracking-tight sm:text-7xl">Restaurantes</h1>
        <p className="text-sm text-ink-soft" role="status" aria-live="polite">{dados ? `${dados.totalElementos} ${dados.totalElementos === 1 ? 'restaurante' : 'restaurantes'}` : ' '}</p>
      </header>

      <form role="search" className="card grid gap-3 p-5 sm:grid-cols-2 lg:grid-cols-4" onSubmit={(e) => e.preventDefault()}>
        {CAMPOS.map(([k, rotulo]) => (
          <label key={k} className="text-xs font-semibold text-ink-soft">{rotulo}<input className="input mt-1" value={local[k]} onChange={(e) => setLocal({ ...local, [k]: e.target.value })} /></label>
        ))}
      </form>

      {erro ? <ErroApi erro={erro} onTentar={recarregar} />
        : !dados ? <Carregando lento={lento} texto="Carregando restaurantes" />
        : dados.conteudo.length === 0 ? (
          <EstadoVazio
            titulo={filtrando ? 'Nenhum restaurante com esses filtros' : 'Ainda não há restaurantes cadastrados'}
            texto={filtrando ? 'Tente outra cidade, bairro ou nome.' : 'Seja o primeiro: crie o perfil do seu restaurante.'}
            acao={filtrando ? { onClick: () => { setLocal({ texto: '', cidade: '', estado: '', bairro: '' }); setParams(new URLSearchParams()) }, rotulo: 'Limpar filtros' } : { to: '/onboarding', rotulo: 'Cadastrar restaurante' }}
          />
        ) : (
          <div className={`space-y-6 transition-opacity ${carregando ? 'opacity-60' : ''}`}>
            {dados.conteudo.map((r) => {
              const resumo = r.chefs?.[0]
              // O diretório fornece a foto atual da conta; priorize o vínculo do próprio chef.
              const chefDoDiretorio = chefs.dados?.conteudo.find((c) => c.idRestaurante === r.id)
                ?? chefs.dados?.conteudo.find((c) => resumo && c.id === resumo.id)
              const chef = chefDoDiretorio
                ? {
                    id: chefDoDiretorio.id,
                    username: chefDoDiretorio.username,
                    foto: chefDoDiretorio.foto,
                    especializacao: chefDoDiretorio.especializacao,
                  }
                : resumo

              return <RestauranteComChef key={r.id} restaurante={r} chef={chef} />
            })}
          </div>
        )}
      <Paginacao pagina={pagina} total={dados?.totalPaginas ?? 1} onMudar={(p) => { const n = new URLSearchParams(params); if (p === 1) n.delete('pagina'); else n.set('pagina', String(p)); setParams(n) }} />
    </div>
  )
}
