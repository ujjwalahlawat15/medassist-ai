import { QueryClient } from '@tanstack/react-query'

import { ApiError } from '../services/apiError'

/** Retries only transient failures (network, 5xx); never 4xx, which retrying cannot fix. */
export function createQueryClient() {
  return new QueryClient({
    defaultOptions: {
      queries: {
        staleTime: 30_000,
        refetchOnWindowFocus: false,
        retry: (failureCount, error) => {
          if (error instanceof ApiError && error.status !== null && error.status < 500) return false
          return failureCount < 2
        },
      },
      mutations: { retry: false },
    },
  })
}
