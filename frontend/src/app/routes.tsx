import type { RouteObject } from 'react-router'

import { SystemStatusPage } from '../features/system/SystemStatusPage'
import { AppShell } from '../layouts/AppShell'
import { NotFoundPage } from './NotFoundPage'

export const routes: RouteObject[] = [
  {
    element: <AppShell />,
    children: [
      { index: true, element: <SystemStatusPage /> },
      { path: '*', element: <NotFoundPage /> },
    ],
  },
]
