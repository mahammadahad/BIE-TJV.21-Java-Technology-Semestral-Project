import React, { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Navbar.css';

const Navbar = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [menuOpen, setMenuOpen] = useState(false);

  const handleLogout = () => {
    logout();
    navigate('/login');
    setMenuOpen(false);
  };

  const closeMenu = () => {
    setMenuOpen(false);
  };

  return (
    <nav className="navbar">
      <div className="nav-container">
        <Link to="/" className="nav-logo">
          <div className="logo-icon">
            <i className="fas fa-dumbbell"></i>
          </div>
          <span className="logo-text">FIT-TRACK</span>
        </Link>
        
        {user && (
          <button 
            className="mobile-menu-toggle" 
            onClick={() => setMenuOpen(!menuOpen)}
            aria-label="Toggle menu"
          >
            <i className={`fas ${menuOpen ? 'fa-times' : 'fa-bars'}`}></i>
          </button>
        )}

        <div className={`nav-links ${menuOpen ? 'active' : ''}`}>
          {user ? (
            <>
              <NavLink 
                to="/" 
                end 
                className={({ isActive }) => isActive ? "nav-item active" : "nav-item"}
                onClick={closeMenu}
              >
                <i className="fas fa-home"></i>
                <span>Dashboard</span>
              </NavLink>
              <NavLink 
                to="/workouts" 
                className={({ isActive }) => isActive ? "nav-item active" : "nav-item"}
                onClick={closeMenu}
              >
                <i className="fas fa-dumbbell"></i>
                <span>Workouts</span>
              </NavLink>
              <NavLink 
                to="/plans" 
                className={({ isActive }) => isActive ? "nav-item active" : "nav-item"}
                onClick={closeMenu}
              >
                <i className="fas fa-clipboard-list"></i>
                <span>Plans</span>
              </NavLink>
              <NavLink 
                to="/profile" 
                className={({ isActive }) => isActive ? "nav-item active" : "nav-item"}
                onClick={closeMenu}
              >
                <i className="fas fa-user-circle"></i>
                <span>{user.username}</span>
              </NavLink>
              <button onClick={handleLogout} className="nav-item btn-logout">
                <i className="fas fa-sign-out-alt"></i>
                <span>Logout</span>
              </button>
            </>
          ) : (
            <>
              <NavLink 
                to="/login" 
                className={({ isActive }) => isActive ? "nav-item active" : "nav-item"}
                onClick={closeMenu}
              >
                <i className="fas fa-sign-in-alt"></i>
                <span>Login</span>
              </NavLink>
              <NavLink 
                to="/register" 
                className="nav-item btn-signup"
                onClick={closeMenu}
              >
                <i className="fas fa-user-plus"></i>
                <span>Sign Up</span>
              </NavLink>
            </>
          )}
        </div>
      </div>
    </nav>
  );
};

export default Navbar;