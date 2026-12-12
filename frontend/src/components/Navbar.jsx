import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext.jsx'

export default function Navbar() {
  const { user, signOut } = useAuth()
  const navigate = useNavigate()

  const logout = () => {
    signOut()
    navigate('/login')
  }

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <Link to="/" className="brand">
          Cast<span>Call</span>
        </Link>
        <nav className="nav-links">
          <NavLink to="/" end>
            Casting calls
          </NavLink>
          {user?.role === 'ACTOR' && <NavLink to="/profile">My profile</NavLink>}
          {user?.role === 'ACTOR' && <NavLink to="/my-auditions">My auditions</NavLink>}
          {user?.role === 'DIRECTOR' && <NavLink to="/director">Director dashboard</NavLink>}
        </nav>
        <div className="nav-user">
          {user ? (
            <>
              <span className="nav-name">
                {user.name} <small>({user.role === 'DIRECTOR' ? 'Director' : 'Actor'})</small>
              </span>
              <button className="btn btn-ghost" onClick={logout}>
                Log out
              </button>
            </>
          ) : (
            <>
              <Link className="btn btn-ghost" to="/login">
                Log in
              </Link>
              <Link className="btn btn-primary" to="/register">
                Sign up
              </Link>
            </>
          )}
        </div>
      </div>
    </header>
  )
}
