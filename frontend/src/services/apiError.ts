import { isAxiosError } from 'axios'

/** One invalid field from a backend VALIDATION_FAILED problem. */
export interface FieldError {
  field: string
  message: string
}

/**
 * Shape of the backend error body: RFC 9457 problem details plus MedAssist's `code`, `traceId`
 * and `errors` extensions (docs/architecture/04-api-contracts.md §1).
 */
export interface ProblemDetail {
  type?: string
  title?: string
  status?: number
  detail?: string
  instance?: string
  code?: string
  traceId?: string
  errors?: FieldError[]
}

/** Normalised error used everywhere in the UI, whatever went wrong (HTTP error, network, timeout). */
export class ApiError extends Error {
  readonly status: number | null
  readonly code: string
  readonly traceId: string | null
  readonly fieldErrors: FieldError[]

  constructor(params: {
    message: string
    status: number | null
    code: string
    traceId?: string | null
    fieldErrors?: FieldError[]
  }) {
    super(params.message)
    this.name = 'ApiError'
    this.status = params.status
    this.code = params.code
    this.traceId = params.traceId ?? null
    this.fieldErrors = params.fieldErrors ?? []
  }

  get isNetworkError(): boolean {
    return this.status === null
  }
}

function isProblemDetail(value: unknown): value is ProblemDetail {
  return typeof value === 'object' && value !== null && ('code' in value || 'status' in value)
}

/** Converts anything thrown by the HTTP layer into an {@link ApiError}. */
export function toApiError(error: unknown): ApiError {
  if (error instanceof ApiError) {
    return error
  }
  if (isAxiosError(error)) {
    const response = error.response
    if (!response) {
      const timedOut = error.code === 'ECONNABORTED' || error.code === 'ETIMEDOUT'
      return new ApiError({
        message: timedOut
          ? 'The server took too long to respond. Please try again.'
          : 'Cannot reach the MedAssist server. Check your connection and try again.',
        status: null,
        code: timedOut ? 'TIMEOUT' : 'NETWORK_ERROR',
      })
    }
    const body: unknown = response.data
    const headerTraceId = response.headers?.['x-correlation-id']
    if (isProblemDetail(body)) {
      return new ApiError({
        message: body.detail ?? body.title ?? `Request failed with status ${response.status}`,
        status: response.status,
        code: body.code ?? `HTTP_${response.status}`,
        traceId: body.traceId ?? (typeof headerTraceId === 'string' ? headerTraceId : null),
        fieldErrors: Array.isArray(body.errors) ? body.errors : [],
      })
    }
    return new ApiError({
      message: `Request failed with status ${response.status}`,
      status: response.status,
      code: `HTTP_${response.status}`,
      traceId: typeof headerTraceId === 'string' ? headerTraceId : null,
    })
  }
  return new ApiError({
    message: error instanceof Error ? error.message : 'Unexpected error',
    status: null,
    code: 'UNKNOWN_ERROR',
  })
}
