import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { api } from '../api';
import { Link } from 'react-router-dom';
import './Home.css';

const Home = () => {
  const { user } = useAuth();
  const [stats, setStats] = useState({
    totalWorkouts: 0,
    totalMinutes: 0,
    totalHours: 0,
    thisWeek: 0
  });
  const [recentWorkouts, setRecentWorkouts] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchDashboardData = async () => {
      if (!user?.id) return;
      
      try {
        setLoading(true);
        const workouts = await api.workouts.getByUser(user.id);
        
        // Calculate stats
        const total = workouts.reduce((acc, w) => acc + parseInt(w.duration || 0), 0);
        const now = new Date();
        const weekAgo = new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000);
        const thisWeekWorkouts = workouts.filter(w => new Date(w.date) >= weekAgo);
        
        setStats({
          totalWorkouts: workouts.length,
          totalMinutes: total,
          totalHours: (total / 60).toFixed(1),
          thisWeek: thisWeekWorkouts.length
        });
        
        // Get 5 most recent workouts
        const sorted = [...workouts].sort((a, b) => new Date(b.date) - new Date(a.date));
        setRecentWorkouts(sorted.slice(0, 5));
        
      } catch (err) {
        console.error('Failed to fetch dashboard data:', err);
      } finally {
        setLoading(false);
      }
    };

    fetchDashboardData();
  }, [user]);

  const getWorkoutIcon = (type) => {
    switch(type) {
      case 'Strength Training': return 'fa-dumbbell';
      case 'Cardio': return 'fa-running';
      case 'HIIT': return 'fa-bolt';
      case 'Yoga': return 'fa-spa';
      case 'Sports': return 'fa-football-ball';
      default: return 'fa-fire';
    }
  };

  const getTimeAgo = (date) => {
    const now = new Date();
    const workoutDate = new Date(date);
    const diffMs = now - workoutDate;
    const diffHours = Math.floor(diffMs / (1000 * 60 * 60));
    const diffDays = Math.floor(diffHours / 24);
    
    if (diffDays === 0) {
      if (diffHours === 0) return 'Less than an hour ago';
      return `${diffHours} hour${diffHours > 1 ? 's' : ''} ago`;
    }
    if (diffDays === 1) return 'Yesterday';
    if (diffDays < 7) return `${diffDays} days ago`;
    return workoutDate.toLocaleDateString();
  };

  return (
    <div className="home-page">
      <header className="home-header">
        <div>
          <h1>Welcome back, <span className="highlight">{user?.username || 'Athlete'}</span>!</h1>
          <p>Track your progress and stay motivated on your fitness journey.</p>
        </div>
      </header>
      
      {loading ? (
        <div className="loading-container">
          <div className="spinner"></div>
          <p>Loading your dashboard...</p>
        </div>
      ) : (
        <>
          {/* Stats Overview */}
          <div className="stats-grid">
            <div className="stat-card">
              <div className="stat-icon icon-work">
                <i className="fas fa-dumbbell"></i>
              </div>
              <div className="stat-info">
                <h3>Total Workouts</h3>
                <p className="stat-value">{stats.totalWorkouts}</p>
              </div>
            </div>

            <div className="stat-card">
              <div className="stat-icon icon-time">
                <i className="fas fa-clock"></i>
              </div>
              <div className="stat-info">
                <h3>Total Minutes</h3>
                <p className="stat-value">{stats.totalMinutes}</p>
              </div>
            </div>

            <div className="stat-card">
              <div className="stat-icon icon-burn">
                <i className="fas fa-fire"></i>
              </div>
              <div className="stat-info">
                <h3>Total Hours</h3>
                <p className="stat-value">{stats.totalHours}</p>
              </div>
            </div>

            <div className="stat-card">
              <div className="stat-icon icon-week">
                <i className="fas fa-calendar-week"></i>
              </div>
              <div className="stat-info">
                <h3>This Week</h3>
                <p className="stat-value">{stats.thisWeek}</p>
              </div>
            </div>
          </div>

          {/* Dashboard Content */}
          <div className="dashboard-content">
            {/* Recent Activity */}
            <div className="card">
              <div className="card-header">
                <h2>
                  <i className="fas fa-history"></i>
                  Recent Activity
                </h2>
                <Link to="/workouts" className="btn-text">
                  View All <i className="fas fa-arrow-right"></i>
                </Link>
              </div>
              
              {recentWorkouts.length === 0 ? (
                <div className="empty-state-small">
                  <i className="fas fa-clipboard-list"></i>
                  <p>No workouts logged yet.</p>
                  <Link to="/workouts" className="btn btn-primary-small">
                    <i className="fas fa-plus"></i>
                    Log Your First Workout
                  </Link>
                </div>
              ) : (
                <div className="activity-list">
                  {recentWorkouts.map((workout) => (
                    <div key={workout.id} className="activity-item">
                      <div className="activity-icon">
                        <i className={`fas ${getWorkoutIcon(workout.type)}`}></i>
                      </div>
                      <div className="activity-details">
                        <h4 className="activity-title">{workout.type || 'Workout'}</h4>
                        <p className="activity-meta">
                          {getTimeAgo(workout.date)}
                        </p>
                        {workout.notes && (
                          <p className="activity-notes">{workout.notes}</p>
                        )}
                      </div>
                      <div className="activity-duration">
                        <i className="fas fa-stopwatch"></i>
                        {workout.duration} min
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>

            {/* Quick Actions Sidebar */}
            <div className="sidebar">
              <div className="card">
                <h2>
                  <i className="fas fa-bolt"></i>
                  Quick Actions
                </h2>
                <div className="quick-actions">
                  <Link to="/workouts" className="action-btn">
                    <i className="fas fa-plus-circle"></i>
                    <div>
                      <h4>Log Workout</h4>
                      <p>Record your session</p>
                    </div>
                  </Link>
                  
                  <Link to="/plans" className="action-btn">
                    <i className="fas fa-list-ul"></i>
                    <div>
                      <h4>Browse Plans</h4>
                      <p>Find your next workout</p>
                    </div>
                  </Link>
                  
                  <Link to="/profile" className="action-btn">
                    <i className="fas fa-user-cog"></i>
                    <div>
                      <h4>Update Profile</h4>
                      <p>Edit your information</p>
                    </div>
                  </Link>
                </div>
              </div>

              {/* Motivation Card */}
              <div className="card motivation-card">
                <div className="motivation-icon">
                  <i className="fas fa-trophy"></i>
                </div>
                <h3>Keep Going!</h3>
                <p>
                  {stats.totalWorkouts === 0 
                    ? "Start your fitness journey today!" 
                    : stats.thisWeek >= 3 
                    ? "Amazing work this week! Keep it up!" 
                    : "You're doing great! Stay consistent!"}
                </p>
              </div>
            </div>
          </div>
        </>
      )}
    </div>
  );
};

export default Home;