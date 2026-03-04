import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { api } from '../api';
import './Login.css';

const Login = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
  e.preventDefault();
  setError('');

  try {
    const userData = await api.users.getByUsername(username);
    
    // In your api-docs, User has a password field. 
    // We compare it here since there's no backend /login endpoint.
    if (userData && userData.password === password) {
      login(userData);
      navigate('/');
    } else {
      setError('Invalid username or password');
    }
  } catch (err) {
    setError('User not found or server is offline');
  }
};


  return (
    <div className="login-container">
      <form className="login-card" onSubmit={handleSubmit}>
        <i className="fas fa-user-shield login-icon"></i>
        <h2>Welcome Back</h2>
        <p>Sign in to your fitness dashboard</p>
        
        {error && <div className="error-msg">{error}</div>}

        <div className="input-group">
          <label>Username</label>
          <input 
            type="text" 
            value={username} 
            onChange={(e) => setUsername(e.target.value)} 
            placeholder="Enter your username"
            required 
          />
        </div>

        <div className="input-group">
          <label>Password</label>
          <input 
            type="password" 
            value={password} 
            onChange={(e) => setPassword(e.target.value)} 
            placeholder="••••••••"
            required 
          />
        </div>

        <button type="submit" className="btn btn-primary">Sign In</button>
      </form>
    </div>
  );
};

export default Login;