import { AxiosError, AxiosHeaders, type AxiosResponse } from 'axios'
import { describe, expect, it } from 'vitest'

import { ApiError, toApiError } from './apiError'

function axiosErrorWith(status: number, data: unknown, headers: Record<string, string> = {}) {
  const response = {
    status,
    statusText: '',
    data,
    headers,
    config: { headers: new AxiosHeaders() },
  } as AxiosResponse
  return new AxiosError('Request failed', 'ERR_BAD_RESPONSE', response.config, null, response)
}

describe('toApiError', () => {
  it('maps a backend problem detail including field errors', () => {
    const error = toApiError(
      axiosErrorWith(400, {
        status: 400,
        code: 'VALIDATION_FAILED',
        detail: 'Request validation failed',
        traceId: 'trace-1234',
        errors: [{ field: 'name', message: 'must not be blank' }],
      }),
    )

    expect(error).toBeInstanceOf(ApiError)
    expect(error.status).toBe(400)
    expect(error.code).toBe('VALIDATION_FAILED')
    expect(error.message).toBe('Request validation failed')
    expect(error.traceId).toBe('trace-1234')
    expect(error.fieldErrors).toEqual([{ field: 'name', message: 'must not be blank' }])
  })

  it('falls back to the correlation header when the body has no traceId', () => {
    const error = toApiError(axiosErrorWith(502, '<html>Bad gateway</html>', { 'x-correlation-id': 'hdr-5678' }))

    expect(error.status).toBe(502)
    expect(error.code).toBe('HTTP_502')
    expect(error.traceId).toBe('hdr-5678')
  })

  it('reports network failures with a null status', () => {
    const error = toApiError(new AxiosError('Network Error', 'ERR_NETWORK'))

    expect(error.isNetworkError).toBe(true)
    expect(error.code).toBe('NETWORK_ERROR')
  })

  it('reports timeouts distinctly', () => {
    expect(toApiError(new AxiosError('timeout', 'ECONNABORTED')).code).toBe('TIMEOUT')
  })

  it('wraps unknown errors', () => {
    const error = toApiError(new Error('boom'))

    expect(error.code).toBe('UNKNOWN_ERROR')
    expect(error.message).toBe('boom')
  })
})
