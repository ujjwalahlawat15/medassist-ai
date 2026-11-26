import { NavLink, Outlet } from 'react-router'

const navigation = [{ to: '/', label: 'System status' }]

/**
 * Application frame: top bar and primary navigation. Navigation entries are added as each module
 * ships (and become permission-aware in Phase 2); there are no placeholder links to unbuilt features.
 */
export function AppShell() {
  return (
    <div className="min-h-svh">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex h-14 max-w-6xl items-center gap-8 px-4 sm:px-6">
          <span className="flex items-center gap-2 font-semibold text-slate-900">
            <span aria-hidden="true" className="grid size-7 place-items-center rounded-md bg-brand-600 text-sm text-white">
              M
            </span>
            MedAssist AI
          </span>
          <nav aria-label="Primary" className="flex gap-1">
            {navigation.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                end
                className={({ isActive }) =>
                  `rounded-md px-3 py-1.5 text-sm font-medium ${
                    isActive ? 'bg-brand-50 text-brand-700' : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'
                  }`
                }
              >
                {item.label}
              </NavLink>
            ))}
          </nav>
        </div>
      </header>
      <main className="mx-auto max-w-6xl px-4 py-8 sm:px-6">
        <Outlet />
      </main>
    </div>
  )
}
