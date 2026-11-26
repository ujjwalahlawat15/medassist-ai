import { screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'

import { server } from '../../test/server'
import { renderRoute } from '../../test/render'

const info = { build: { version: '0.0.1-SNAPSHOT' }, java: { version: '17.0.10' } }

describe('SystemStatusPage', () => {
  it('shows backend and database as operational with the build version', async () => {
    server.use(
      http.get('/actuator/health', () =>
        HttpResponse.json({ status: 'UP', components: { db: { status: 'UP' }, ping: { status: 'UP' } } }),
      ),
      http.get('/actuator/info', () => HttpResponse.json(info)),
    )

    renderRoute('/')

    const overall = (await screen.findByText('Overall')).closest('div')!
    expect(within(overall).getByText('Operational')).toBeInTheDocument()
    const db = screen.getByText('Database (PostgreSQL)').closest('div')!
    expect(within(db).getByText('Operational')).toBeInTheDocument()
    expect(await screen.findByText('0.0.1-SNAPSHOT')).toBeInTheDocument()
  })

  it('treats a 503 health response as DOWN data rather than an error', async () => {
    server.use(
      http.get('/actuator/health', () =>
        HttpResponse.json({ status: 'DOWN', components: { db: { status: 'DOWN' } } }, { status: 503 }),
      ),
      http.get('/actuator/info', () => HttpResponse.json(info)),
    )

    renderRoute('/')

    const db = (await screen.findByText('Database (PostgreSQL)')).closest('div')!
    expect(within(db).getByText('Unavailable')).toBeInTheDocument()
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
  })

  it('shows an error with a retry when the backend cannot be reached, and recovers', async () => {
    let healthy = false
    server.use(
      http.get('/actuator/health', () =>
        healthy ? HttpResponse.json({ status: 'UP' }) : HttpResponse.error(),
      ),
      http.get('/actuator/info', () => HttpResponse.json(info)),
    )

    renderRoute('/')

    const alert = await screen.findByRole('alert')
    expect(within(alert).getByText('Backend unreachable')).toBeInTheDocument()

    healthy = true
    await userEvent.click(within(alert).getByRole('button', { name: 'Try again' }))

    expect(await screen.findByText('Operational')).toBeInTheDocument()
  })

  it('shows the trace id from a problem response so users can report it', async () => {
    server.use(
      http.get('/actuator/health', () =>
        HttpResponse.json(
          { status: 500, code: 'INTERNAL_ERROR', detail: 'An unexpected error occurred.', traceId: 'trace-abc-123' },
          { status: 500, headers: { 'Content-Type': 'application/problem+json' } },
        ),
      ),
      http.get('/actuator/info', () => HttpResponse.json(info)),
    )

    renderRoute('/')

    expect(await screen.findByText('Reference: trace-abc-123')).toBeInTheDocument()
  })
})
