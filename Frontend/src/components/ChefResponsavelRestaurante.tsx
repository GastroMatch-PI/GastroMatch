import { ChefHat } from 'lucide-react'
import type { PointerEvent as ReactPointerEvent } from 'react'
import { Link } from 'react-router-dom'
import { Avatar } from './Photo'
import type { ChefPerfil, ChefResumo } from '../lib/apiTipos'
import { useApi } from '../lib/useApi'

export default function ChefResponsavelRestaurante({ chef, ativo = true }: { chef?: ChefResumo; ativo?: boolean }) {
  const perfil = useApi<ChefPerfil>(chef && !chef.foto ? `/chefs/${chef.id}` : null)
  const foto = chef?.foto || perfil.dados?.foto
  const nome = chef?.username || perfil.dados?.username

  const moverFoto = (event: ReactPointerEvent<HTMLAnchorElement>) => {
    if (event.pointerType === 'touch' || window.matchMedia('(prefers-reduced-motion: reduce)').matches) return
    const area = event.currentTarget.getBoundingClientRect()
    const x = ((event.clientX - area.left) / area.width) * 2 - 1
    const y = ((event.clientY - area.top) / area.height) * 2 - 1
    event.currentTarget.style.setProperty('--chef-rotate-x', `${-y * 12}deg`)
    event.currentTarget.style.setProperty('--chef-rotate-y', `${x * 12}deg`)
  }

  const resetarFoto = (event: ReactPointerEvent<HTMLAnchorElement>) => {
    event.currentTarget.style.setProperty('--chef-rotate-x', '0deg')
    event.currentTarget.style.setProperty('--chef-rotate-y', '0deg')
  }

  return (
    <aside className="card aspect-square w-full flex flex-col items-center justify-center gap-2 p-4 text-center">
      {chef ? (
        <Link
          to={`/chef/${chef.id}`}
          onPointerMove={moverFoto}
          onPointerLeave={resetarFoto}
          tabIndex={ativo ? 0 : -1}
          aria-label={`Ver perfil de ${nome ?? 'chef do restaurante'}`}
          className="chef-responsavel-link group flex min-h-0 flex-col items-center gap-2 rounded-2xl p-1.5 outline-none focus-visible:ring-4 focus-visible:ring-terra/30"
        >
          <Avatar
            foto={foto}
            alt={nome ? `Foto de ${nome}` : 'Foto do chef'}
            className="chef-responsavel-foto h-44 w-44 border-2 border-white shadow-soft"
          />
          <span className="max-w-full break-words font-display text-base font-bold leading-tight text-ink transition-colors group-hover:text-terra">
            {nome ?? 'Perfil de chef'}
          </span>
          <span className="text-[0.65rem] font-bold uppercase tracking-wider text-ink-soft">Chef do restaurante</span>
        </Link>
      ) : (
        <div className="flex flex-col items-center gap-2 text-ink-faint">
          <span className="flex h-44 w-44 items-center justify-center rounded-full border border-line bg-peach text-terra">
            <ChefHat size={40} aria-hidden="true" />
          </span>
          <span className="max-w-full break-words font-display text-base font-bold leading-tight text-ink">Nenhum chef vinculado</span>
          <span className="text-[0.65rem] font-bold uppercase tracking-wider text-ink-soft">Chef do restaurante</span>
        </div>
      )}
    </aside>
  )
}
