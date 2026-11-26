import { screen } from '@testing-library/react'
import { http, HttpResponse } from 'msw'
import { describe, expect, it } from 'vitest'

import { server } from '../test/server'
import { renderRoute } from '../test/render'

describe('routing', () => {
  it('renders the 404 page inside the app shell for unknown paths', async () => {
    renderRoute('/does-not-exist')

    expect(await screen.findByRole('heading', { name: 'Page not found' })).toBeInTheDocument()
    expect(screen.getByRole('navigation', { name: 'Primary' })).toBeInTheDocument()
  })

  it('marks the active navigation item', async () => {
    server.use(
      http.get('/actuator/health', () => HttpResponse.json({ status: 'UP' })),
      http.get('/actuator/info', () => HttpResponse.json({})),
    )

    renderRoute('/')

    expect(await screen.findByRole('link', { name: 'System status' })).toHaveAttribute('aria-current', 'page')
  })
})
