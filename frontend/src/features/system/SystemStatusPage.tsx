import { Button } from '../../components/Button'
import { Card } from '../../components/Card'
import { ErrorState } from '../../components/ErrorState'
import { Skeleton } from '../../components/Skeleton'
import { StatusBadge } from '../../components/StatusBadge'
import { type HealthStatus, useHealth, useInfo } from './api'

const statusLabel: Record<HealthStatus, string> = {
  UP: 'Operational',
  DOWN: 'Unavailable',
  OUT_OF_SERVICE: 'Out of service',
  UNKNOWN: 'Unknown',
}

function toneFor(status: HealthStatus) {
  if (status === 'UP') return 'success' as const
  if (status === 'DOWN') return 'danger' as const
  if (status === 'OUT_OF_SERVICE') return 'warning' as const
  return 'neutral' as const
}

const componentNames: Record<string, string> = {
  db: 'Database (PostgreSQL)',
  diskSpace: 'Disk space',
  ping: 'Application',
  livenessState: 'Liveness',
  readinessState: 'Readiness',
  ssl: 'TLS certificates',
}

/**
 * Shows whether the frontend can reach the backend and whether the backend and its database are healthy.
 * This is the Phase 1 proof that frontend, backend and PostgreSQL are wired together.
 */
export function SystemStatusPage() {
  const health = useHealth()
  const info = useInfo()

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-semibold tracking-tight text-slate-900">System status</h1>
        <p className="mt-1 text-sm text-slate-600">Live connection check between this app, the API and the database.</p>
      </div>

      <Card
        title="Backend API"
        actions={
          <Button variant="secondary" onClick={() => void health.refetch()} disabled={health.isFetching}>
            {health.isFetching ? 'Checking…' : 'Refresh'}
          </Button>
        }
      >
        {health.isPending && (
          <div className="space-y-2" aria-label="Loading system status">
            <Skeleton className="h-5 w-40" />
            <Skeleton className="h-4 w-64" />
          </div>
        )}

        {health.isError && (
          <ErrorState title="Backend unreachable" error={health.error} onRetry={() => void health.refetch()} />
        )}

        {health.isSuccess && (
          <dl className="space-y-3 text-sm">
            <div className="flex items-center justify-between">
              <dt className="font-medium text-slate-700">Overall</dt>
              <dd>
                <StatusBadge tone={toneFor(health.data.status)} label={statusLabel[health.data.status] ?? health.data.status} />
              </dd>
            </div>
            {Object.entries(health.data.components ?? {}).map(([name, component]) => (
              <div key={name} className="flex items-center justify-between">
                <dt className="text-slate-600">{componentNames[name] ?? name}</dt>
                <dd>
                  <StatusBadge tone={toneFor(component.status)} label={statusLabel[component.status] ?? component.status} />
                </dd>
              </div>
            ))}
          </dl>
        )}
      </Card>

      <Card title="Build">
        {info.isSuccess ? (
          <dl className="grid grid-cols-1 gap-3 text-sm sm:grid-cols-2">
            <div>
              <dt className="text-slate-500">API version</dt>
              <dd className="font-medium text-slate-900">{info.data.build?.version ?? 'unknown'}</dd>
            </div>
            <div>
              <dt className="text-slate-500">Java runtime</dt>
              <dd className="font-medium text-slate-900">{info.data.java?.version ?? 'unknown'}</dd>
            </div>
          </dl>
        ) : info.isError ? (
          <p className="text-sm text-slate-500">Build information is not available.</p>
        ) : (
          <Skeleton className="h-4 w-48" />
        )}
      </Card>
    </div>
  )
}
