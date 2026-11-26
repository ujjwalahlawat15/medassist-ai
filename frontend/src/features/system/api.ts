import { useQuery } from '@tanstack/react-query'

import { http } from '../../services/http'

export type HealthStatus = 'UP' | 'DOWN' | 'OUT_OF_SERVICE' | 'UNKNOWN'

export interface HealthComponent {
  status: HealthStatus
}

/** Spring Boot Actuator health. `components` is only present when the backend shows details (dev profile). */
export interface HealthResponse {
  status: HealthStatus
  components?: Record<string, HealthComponent>
}

export interface InfoResponse {
  build?: { version?: string; name?: string; time?: string }
  java?: { version?: string }
}

export const systemKeys = {
  health: ['system', 'health'] as const,
  info: ['system', 'info'] as const,
}

export async function fetchHealth(): Promise<HealthResponse> {
  // Actuator answers 503 with a valid body when the application is DOWN; treat that as data, not an error.
  const response = await http.get<HealthResponse>('/actuator/health', {
    validateStatus: (status) => status === 200 || status === 503,
  })
  return response.data
}

export async function fetchInfo(): Promise<InfoResponse> {
  const response = await http.get<InfoResponse>('/actuator/info')
  return response.data
}

export function useHealth() {
  return useQuery({ queryKey: systemKeys.health, queryFn: fetchHealth, refetchInterval: 30_000 })
}

export function useInfo() {
  return useQuery({ queryKey: systemKeys.info, queryFn: fetchInfo, staleTime: 5 * 60_000 })
}
