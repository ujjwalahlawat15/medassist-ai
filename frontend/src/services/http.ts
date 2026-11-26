import axios from 'axios'

import { toApiError } from './apiError'

/**
 * Shared HTTP client. Requests are same-origin (`/api`, `/actuator`): the Vite dev server proxies
 * them to the backend locally, and the production web server/CDN does the same.
 *
 * Every request carries an `X-Correlation-Id` so browser and server logs can be joined; the backend
 * echoes it back as the `traceId` in error bodies. All failures are converted to `ApiError`.
 */
export const http = axios.create({
  baseURL: '/',
  timeout: 15_000,
  headers: { Accept: 'application/json, application/problem+json' },
})

http.interceptors.request.use((config) => {
  config.headers.set('X-Correlation-Id', crypto.randomUUID())
  return config
})

http.interceptors.response.use(
  (response) => response,
  (error: unknown) => Promise.reject(toApiError(error)),
)
