import { Navigate, Route, Routes } from 'react-router-dom'
import { AppLayout } from '@/components/layout/AppLayout'
import { ProtectedRoute } from '@/components/common/ProtectedRoute'
import { LoginPage } from '@/pages/LoginPage'
import { DashboardPage } from '@/pages/DashboardPage'
import { SystemsPage } from '@/pages/SystemsPage'
import { SystemBuilderPage } from '@/pages/SystemBuilderPage'
import { PermissionMatrixPage } from '@/pages/PermissionMatrixPage'
import { SodMatrixPage } from '@/pages/SodMatrixPage'
import { GraphPage } from '@/pages/GraphPage'
import { AssessmentPage } from '@/pages/AssessmentPage'
import { ReportPage } from '@/pages/ReportPage'

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route
        element={
          <ProtectedRoute>
            <AppLayout />
          </ProtectedRoute>
        }
      >
        <Route path="/dashboard" element={<DashboardPage />} />
        <Route path="/systems" element={<SystemsPage />} />
        <Route path="/systems/new" element={<SystemBuilderPage />} />
        <Route path="/systems/:id" element={<SystemBuilderPage />} />
        <Route path="/systems/:id/matrix" element={<PermissionMatrixPage />} />
        <Route path="/systems/:id/sod" element={<SodMatrixPage />} />
        <Route path="/systems/:id/graph" element={<GraphPage />} />
        <Route path="/systems/:id/assess" element={<AssessmentPage />} />
        <Route path="/systems/:id/report/:aid" element={<ReportPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  )
}
