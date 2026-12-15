import { Routes, Route } from 'react-router-dom'
import Container from '@mui/material/Container'
import Navbar from './components/Navbar.jsx'
import ProtectedRoute from './components/ProtectedRoute.jsx'
import LoginPage from './pages/LoginPage.jsx'
import RegisterPage from './pages/RegisterPage.jsx'
import DashboardPage from './pages/DashboardPage.jsx'
import ZonesPage from './pages/ZonesPage.jsx'
import VehiclesPage from './pages/VehiclesPage.jsx'
import SessionsPage from './pages/SessionsPage.jsx'
import NewSessionPage from './pages/NewSessionPage.jsx'
import PaymentSuccessPage from './pages/PaymentSuccessPage.jsx'
import PaymentFailedPage from './pages/PaymentFailedPage.jsx'
import PaymentErrorPage from './pages/PaymentErrorPage.jsx'

export default function App() {
  return (
    <>
      <Navbar />
      <Container maxWidth="lg" sx={{ py: 3 }}>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/payment/success" element={<PaymentSuccessPage />} />
          <Route path="/payment/failed" element={<PaymentFailedPage />} />
          <Route path="/payment/error" element={<PaymentErrorPage />} />
          <Route element={<ProtectedRoute />}>
            <Route path="/" element={<DashboardPage />} />
            <Route path="/zones" element={<ZonesPage />} />
            <Route path="/vehicles" element={<VehiclesPage />} />
            <Route path="/sessions" element={<SessionsPage />} />
            <Route path="/sessions/new" element={<NewSessionPage />} />
          </Route>
        </Routes>
      </Container>
    </>
  )
}
