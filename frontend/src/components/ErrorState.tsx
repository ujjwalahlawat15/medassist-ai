import { ApiError } from '../services/apiError'
import { Button } from './Button'

interface ErrorStateProps {
  title?: string
  error: unknown
  onRetry?: () => void
}

/** Standard error panel: user-safe message, optional retry, and the trace id to quote to support. */
export function ErrorState({ title = 'Something went wrong', error, onRetry }: ErrorStateProps) {
  const apiError = error instanceof ApiError ? error : null
  const message = apiError?.message ?? (error instanceof Error ? error.message : 'Unexpected error')
  return (
    <div role="alert" className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-800">
      <p className="font-medium">{title}</p>
      <p className="mt-1">{message}</p>
      {apiError?.traceId && <p className="mt-1 text-xs text-red-700/80">Reference: {apiError.traceId}</p>}
      {onRetry && (
        <Button variant="secondary" className="mt-3" onClick={onRetry}>
          Try again
        </Button>
      )}
    </div>
  )
}
