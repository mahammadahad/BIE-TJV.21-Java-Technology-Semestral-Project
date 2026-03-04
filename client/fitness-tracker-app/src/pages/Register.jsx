import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Register.css';

const Register = () => {
  const [formData, setFormData] = useState({
    username: '',
    email: '',
    password: '',
    age: '',
    weight: '',
    height: '',
    goal: 'Weight Loss'
  });
  const [error, setError] = useState('');
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    try {
      const response = await fetch('http://localhost:8081/api/users', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ...formData,
          age: parseInt(formData.age),
          weight: parseInt(formData.weight),
          height: parseInt(formData.height)
        }),
      });

      if (!response.ok) throw new Error('Registration failed. Username or Email might be taken.');

      const newUser = await response.json();
      login(newUser); // Automatically log them in after registration
      navigate('/');
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="register-container">
      <form className="register-card" onSubmit={handleSubmit}>
        <h2>Create Profile</h2>
        <p>Join the community and start tracking</p>

        {error && <div className="error-msg">{error}</div>}

        <div className="form-grid">
          <div className="input-group">
            <label>Username</label>
            <input name="username" type="text" onChange={handleChange} required />
          </div>
          <div className="input-group">
            <label>Email</label>
            <input name="email" type="email" onChange={handleChange} required />
          </div>
          <div className="input-group">
            <label>Password</label>
            <input name="password" type="password" onChange={handleChange} required />
          </div>
          <div className="input-group">
            <label>Age</label>
            <input name="age" type="number" onChange={handleChange} required />
          </div>
          <div className="input-group">
            <label>Weight (kg)</label>
            <input name="weight" type="number" onChange={handleChange} required />
          </div>
          <div className="input-group">
            <label>Height (cm)</label>
            <input name="height" type="number" onChange={handleChange} required />
          </div>
        </div>

        <div className="input-group">
          <label>Fitness Goal</label>
          <select name="goal" onChange={handleChange} className="matte-select">
            <option value="Weight Loss">Weight Loss</option>
            <option value="Muscle Gain">Muscle Gain</option>
            <option value="Endurance">Endurance</option>
            <option value="General Fitness">General Fitness</option>
          </select>
        </div>

        <button type="submit" className="btn btn-primary">Create Account</button>
        <p className="auth-footer">
          Already have an account? <Link to="/login">Sign In</Link>
        </p>
      </form>
    </div>
  );
};

export default Register;