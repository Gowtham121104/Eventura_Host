import { BrowserRouter, Navigate, Route, Routes, useLocation } from 'react-router-dom'
import { useAuth, homeForRole } from './context/AuthContext'
import LoginPage from './pages/auth/LoginPage'
import RegisterPage from './pages/auth/RegisterPage'
import Placeholder from './pages/Placeholder'
import ClientLayout from './layout/ClientLayout'
import DashboardPage from './pages/client/DashboardPage'
import PackagesPage from './pages/client/PackagesPage'
import ProfilePage from './pages/client/ProfilePage'
import PackageDetailsPage from './pages/client/PackageDetailsPage'
import CustomizePackagePage from './pages/client/CustomizePackagePage'
import ReviewBookingPage from './pages/client/ReviewBookingPage'
import BookingsPage from './pages/client/BookingsPage'
import BookingDetailPage from './pages/client/BookingDetailPage'
import NotificationsPage from './pages/client/NotificationsPage'
import AiResultsPage from './pages/client/AiResultsPage'
import AiChatPage from './pages/client/AiChatPage'
import SubscriptionPage from './pages/client/SubscriptionPage'
import OrganizerLayout from './layout/OrganizerLayout'
import OrganizerDashboardPage from './pages/organizer/OrganizerDashboardPage'
import OrganizerPackagesPage from './pages/organizer/OrganizerPackagesPage'
import OrganizerPackageFormPage from './pages/organizer/OrganizerPackageFormPage'
import OrganizerServicesPage from './pages/organizer/OrganizerServicesPage'
import OrganizerServiceFormPage from './pages/organizer/OrganizerServiceFormPage'
import OrganizerVenuesPage from './pages/organizer/OrganizerVenuesPage'
import OrganizerBookingsPage from './pages/organizer/OrganizerBookingsPage'
import OrganizerProfilePage from './pages/organizer/OrganizerProfilePage'
import {
  OrganizerEventsPage,
  OrganizerEventDetailPage,
  OrganizerEventFormPage,
} from './pages/organizer/OrganizerEventsPage'

/** Route guard — mirrors the splash logic in NavGraph.kt (not logged in → login; role → portal). */
function RequireAuth({ roles, children }: { roles?: Array<'client' | 'organizer' | 'admin'>; children: React.ReactNode }) {
  const { isLoggedIn, user } = useAuth()
  const location = useLocation()
  if (!isLoggedIn || !user) return <Navigate to="/login" state={{ from: location }} replace />
  if (roles && !roles.includes(user.user_type)) return <Navigate to={homeForRole(user.user_type)} replace />
  return <>{children}</>
}

function HomeRedirect() {
  const { isLoggedIn, user } = useAuth()
  if (!isLoggedIn || !user) return <Navigate to="/login" replace />
  return <Navigate to={homeForRole(user.user_type)} replace />
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<HomeRedirect />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />

        {/* Client portal (Phase 1/2 — see IMPLEMENTATION_PLAN.md §2.2) */}
        <Route
          path="/client"
          element={
            <RequireAuth>
              <ClientLayout />
            </RequireAuth>
          }
        >
          <Route index element={<DashboardPage />} />
          <Route path="packages" element={<PackagesPage />} />
          <Route path="packages/:id" element={<PackageDetailsPage />} />
          <Route path="packages/:id/customize" element={<CustomizePackagePage />} />
          <Route path="packages/:id/review" element={<ReviewBookingPage />} />
          <Route path="bookings" element={<BookingsPage />} />
          <Route path="bookings/:id" element={<BookingDetailPage />} />
          <Route path="profile" element={<ProfilePage />} />
          <Route path="notifications" element={<NotificationsPage />} />
          <Route path="subscription" element={<SubscriptionPage />} />
          {/* Single AI screen: the old launcher step was merged into the
              results page (event picker + budget + requirements inline). */}
          <Route path="ai" element={<AiResultsPage />} />
          <Route path="ai/results" element={<Navigate to="/client/ai" replace />} />
          <Route path="ai/chat" element={<AiChatPage />} />
          <Route path="*" element={<Navigate to="/client" replace />} />
        </Route>

        {/* Organizer portal (Phase 3 — see IMPLEMENTATION_PLAN.md §2.3) */}
        <Route
          path="/organizer"
          element={
            <RequireAuth roles={['organizer', 'admin']}>
              <OrganizerLayout />
            </RequireAuth>
          }
        >
          <Route index element={<OrganizerDashboardPage />} />
          <Route path="packages" element={<OrganizerPackagesPage />} />
          <Route path="packages/new" element={<OrganizerPackageFormPage />} />
          <Route path="packages/:id/edit" element={<OrganizerPackageFormPage />} />
          <Route path="services" element={<OrganizerServicesPage />} />
          <Route path="services/new" element={<OrganizerServiceFormPage />} />
          <Route path="services/:id/edit" element={<OrganizerServiceFormPage />} />
          <Route path="venues" element={<OrganizerVenuesPage />} />
          <Route path="bookings" element={<OrganizerBookingsPage />} />
          <Route path="events" element={<OrganizerEventsPage />} />
          <Route path="events/new" element={<OrganizerEventFormPage />} />
          <Route path="events/:id" element={<OrganizerEventDetailPage />} />
          <Route path="events/:id/edit" element={<OrganizerEventFormPage />} />
          <Route path="profile" element={<OrganizerProfilePage />} />
          <Route path="*" element={<Navigate to="/organizer" replace />} />
        </Route>

        {/* Admin panel — pages added in Phase 5 */}
        <Route
          path="/admin/*"
          element={
            <RequireAuth roles={['admin']}>
              <Placeholder
                title="Admin Panel"
                hint="Users, vendors, events, revenue and platform settings will appear here."
              />
            </RequireAuth>
          }
        />

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  )
}
