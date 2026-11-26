import { setupServer } from 'msw/node'

/**
 * MSW server for component/API tests. Handlers are registered per test with `server.use(...)`.
 * MSW is a test tool only: features are considered done only when they work against the real backend.
 */
export const server = setupServer()
