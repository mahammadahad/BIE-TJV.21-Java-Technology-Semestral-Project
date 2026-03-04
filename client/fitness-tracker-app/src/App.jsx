import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Navbar from './components/Navbar';
import Home from './pages/Home';
import Login from './pages/Login';
import Register from './pages/Register';
import Workouts from './pages/Workouts';
import Plans from './pages/Plans';
import PlanDetails from './pages/PlanDetails';
import Profile from './pages/Profile';
import './App.css';
import '@fortawesome/fontawesome-free/css/all.min.css';

/**
 * A wrapper for routes that require a logged-in user.
 * It also handles the loading state from AuthContext.
 */
const ProtectedRoute = ({ children }) => {
  const { user, loading } = useAuth();
  
  if (loading) {
    return (
      <div className="loading-screen">
        <div className="spinner"></div>
        <p>Initializing Fit-Track...</p>
      </div>
    );
  }
  
  return user ? children : <Navigate to="/login" replace />;
};

function App() {
  return (
    <AuthProvider>
      <Router>
        <div className="app-container">
          <Navbar />
          <main className="main-content">
            <Routes>
              {/* Public Access */}
              <Route path="/login" element={<Login />} />
              <Route path="/register" element={<Register />} />
              
              {/* Private Access - Main Dashboard */}
              <Route path="/" element={
                <ProtectedRoute>
                  <Home />
                </ProtectedRoute>
              } />

              {/* Private Access - Workout Logging (/api/workouts) */}
              <Route path="/workouts" element={
                <ProtectedRoute>
                  <Workouts />
                </ProtectedRoute>
              } />

              {/* Private Access - Plan Catalog (/api/fitness-plans) */}
              <Route path="/plans" element={
                <ProtectedRoute>
                  <Plans />
                </ProtectedRoute>
              } />

              {/* Private Access - Plan Details (MUST come before catch-all) */}
              <Route path="/plans/:id" element={
                <ProtectedRoute>
                  <PlanDetails />
                </ProtectedRoute>
              } />

              {/* Private Access - User Metrics (/api/users/{id}) */}
              <Route path="/profile" element={
                <ProtectedRoute>
                  <Profile />
                </ProtectedRoute>
              } />
              
              {/* Catch-all: Redirect unknown routes back home (MUST be last) */}
              <Route path="*" element={<Navigate to="/" replace />} />
            </Routes>
          </main>
        </div>
      </Router>
    </AuthProvider>
  );
}

export default App;