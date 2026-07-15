import { lazy, Suspense } from 'react'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { Loader2 } from 'lucide-react'
import Layout from './components/Layout'
import { ROUTES } from './constants/routes'

const SchedulePage = lazy(() => import('./pages/SchedulePage'))
const AiPlansPage = lazy(() => import('./pages/AiPlansPage'))
const ProfilePage = lazy(() => import('./pages/ProfilePage'))
const CommunityPage = lazy(() => import('./pages/CommunityPage'))

function Loading() {
  return (
    <div className="flex min-h-[50vh] items-center justify-center">
      <Loader2 className="h-8 w-8 animate-spin text-primary-600" />
    </div>
  )
}

export default function App() {
  return (
    <BrowserRouter>
      <Suspense fallback={<Loading />}>
        <Routes>
          <Route path="/" element={<Layout />}>
            <Route index element={<Navigate to={ROUTES.schedule} replace />} />
            <Route path="schedule" element={<SchedulePage />} />
            <Route path="ai-plans" element={<AiPlansPage />} />
            <Route path="profile" element={<ProfilePage />} />
            <Route path="community" element={<CommunityPage />} />
          </Route>
        </Routes>
      </Suspense>
    </BrowserRouter>
  )
}
