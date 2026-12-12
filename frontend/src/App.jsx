import { Navigate, Route, Routes } from 'react-router-dom'
import { useAuth } from './AuthContext.jsx'
import Navbar from './components/Navbar.jsx'
import Calls from './pages/Calls.jsx'
import Login from './pages/Login.jsx'
import Register from './pages/Register.jsx'
import Profile from './pages/Profile.jsx'
import MyAuditions from './pages/MyAuditions.jsx'
import DirectorDashboard from './pages/DirectorDashboard.jsx'

// Only lets users with the right role open a page.
function RequireRole({ role, children }) {
  const { user } = useAuth()
  if (!user) return <Navigate to="/login" replace />
  if (user.role !== role) return <Navigate to="/" replace />
  return children
}

export default function App() {
  return (
    <>
      <Navbar />
      <main className="container">
        <Routes>
          <Route path="/" element={<Calls />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route
            path="/profile"
            element={
              <RequireRole role="ACTOR">
                <Profile />
              </RequireRole>
            }
          />
          <Route
            path="/my-auditions"
            element={
              <RequireRole role="ACTOR">
                <MyAuditions />
              </RequireRole>
            }
          />
          <Route
            path="/director"
            element={
              <RequireRole role="DIRECTOR">
                <DirectorDashboard />
              </RequireRole>
            }
          />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </>
  )
}
