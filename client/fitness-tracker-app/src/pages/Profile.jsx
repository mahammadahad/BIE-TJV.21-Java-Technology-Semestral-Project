import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { api } from '../api';
import './Profile.css';

const Profile = () => {
  const { user } = useAuth();
  const [profileData, setProfileData] = useState(null);
  const [isEditing, setIsEditing] = useState(false);
  const [msg, setMsg] = useState({ text: '', type: '' });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (user?.id) {
      api.users.getById(user.id)
        .then(data => {
          setProfileData(data);
          setLoading(false);
        })
        .catch(err => {
          console.error("Could not load profile", err);
          setLoading(false);
        });
    }
  }, [user]);

  const handleUpdate = async (e) => {
    e.preventDefault();
    try {
      await api.users.update(user.id, profileData);
      setMsg({ text: 'Profile updated successfully!', type: 'success' });
      setIsEditing(false);
      setTimeout(() => setMsg({ text: '', type: '' }), 3000);
    } catch (err) {
      setMsg({ text: 'Failed to update profile.', type: 'error' });
      setTimeout(() => setMsg({ text: '', type: '' }), 3000);
    }
  };

  const calculateBMI = () => {
    if (profileData?.weight && profileData?.height) {
      const heightInMeters = profileData.height / 100;
      const bmi = (profileData.weight / (heightInMeters * heightInMeters)).toFixed(1);
      return bmi;
    }
    return null;
  };

  const getBMICategory = (bmi) => {
    if (!bmi) return null;
    if (bmi < 18.5) return { label: 'Underweight', color: '#2196f3' };
    if (bmi < 25) return { label: 'Normal', color: '#4caf50' };
    if (bmi < 30) return { label: 'Overweight', color: '#ff9800' };
    return { label: 'Obese', color: '#f44336' };
  };

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner"></div>
        <p>Loading your profile...</p>
      </div>
    );
  }

  if (!profileData) {
    return (
      <div className="error-container">
        <i className="fas fa-exclamation-triangle"></i>
        <h2>Unable to load profile</h2>
        <p>Please try refreshing the page</p>
      </div>
    );
  }

  const bmi = calculateBMI();
  const bmiCategory = getBMICategory(bmi);

  return (
    <div className="profile-page">
      <div className="profile-header-section">
        <div className="profile-avatar">
          <i className="fas fa-user-circle"></i>
        </div>
        <div className="profile-info">
          <h1>{profileData.username}</h1>
          <p className="profile-email">
            <i className="fas fa-envelope"></i>
            {profileData.email}
          </p>
        </div>
      </div>

      {msg.text && (
        <div className={`alert alert-${msg.type}`}>
          <i className={`fas fa-${msg.type === 'success' ? 'check-circle' : 'exclamation-circle'}`}></i>
          {msg.text}
        </div>
      )}

      {bmi && (
        <div className="bmi-card">
          <div className="bmi-header">
            <h3>Body Mass Index</h3>
            <span className="bmi-badge" style={{ background: bmiCategory.color }}>
              {bmiCategory.label}
            </span>
          </div>
          <div className="bmi-value">
            {bmi}
            <span className="bmi-unit">BMI</span>
          </div>
        </div>
      )}

      <div className="profile-card">
        <div className="card-header">
          <h2>
            <i className="fas fa-user-cog"></i>
            Personal Information
          </h2>
          {!isEditing && (
            <button 
              type="button" 
              className="btn-edit" 
              onClick={() => setIsEditing(true)}
            >
              <i className="fas fa-edit"></i>
              Edit
            </button>
          )}
        </div>

        <form onSubmit={handleUpdate} className="profile-form">
          <div className="form-grid">
            <div className="input-group">
              <label>
                <i className="fas fa-birthday-cake"></i>
                Age
              </label>
              <input 
                type="number" 
                value={profileData.age || ''} 
                disabled={!isEditing}
                onChange={(e) => setProfileData({...profileData, age: parseInt(e.target.value)})}
                placeholder="Enter your age"
              />
            </div>

            <div className="input-group">
              <label>
                <i className="fas fa-weight"></i>
                Weight (kg)
              </label>
              <input 
                type="number" 
                step="0.1"
                value={profileData.weight || ''} 
                disabled={!isEditing}
                onChange={(e) => setProfileData({...profileData, weight: parseFloat(e.target.value)})}
                placeholder="Enter your weight"
              />
            </div>

            <div className="input-group">
              <label>
                <i className="fas fa-ruler-vertical"></i>
                Height (cm)
              </label>
              <input 
                type="number" 
                value={profileData.height || ''} 
                disabled={!isEditing}
                onChange={(e) => setProfileData({...profileData, height: parseInt(e.target.value)})}
                placeholder="Enter your height"
              />
            </div>

            <div className="input-group">
              <label>
                <i className="fas fa-bullseye"></i>
                Fitness Goal
              </label>
              <select 
                value={profileData.goal || 'Weight Loss'} 
                disabled={!isEditing}
                onChange={(e) => setProfileData({...profileData, goal: e.target.value})}
              >
                <option value="Weight Loss">Weight Loss</option>
                <option value="Muscle Gain">Muscle Gain</option>
                <option value="Endurance">Endurance</option>
                <option value="Maintenance">Maintenance</option>
              </select>
            </div>
          </div>

          {isEditing && (
            <div className="profile-actions">
              <button type="submit" className="btn-save">
                <i className="fas fa-check"></i>
                Save Changes
              </button>
              <button 
                type="button" 
                className="btn-cancel" 
                onClick={() => setIsEditing(false)}
              >
                <i className="fas fa-times"></i>
                Cancel
              </button>
            </div>
          )}
        </form>
      </div>
    </div>
  );
};

export default Profile;