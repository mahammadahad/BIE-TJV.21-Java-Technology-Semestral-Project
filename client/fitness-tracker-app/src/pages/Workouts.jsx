import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { api } from '../api';
import './Workouts.css';

const Workouts = () => {
  const { user } = useAuth();
  const [workouts, setWorkouts] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [editingId, setEditingId] = useState(null);
  const [newWorkout, setNewWorkout] = useState({
    date: new Date().toISOString().slice(0, 16),
    duration: '',
    notes: ''
  });
  const [sortBy, setSortBy] = useState('date-desc');

  useEffect(() => {
    fetchWorkouts();
  }, [user.id]);

  const fetchWorkouts = async () => {
    setLoading(true);
    try {
      const data = await api.workouts.getByUser(user.id);
      setWorkouts(data);
      setError('');
    } catch (err) {
      console.error("Failed to fetch workouts", err);
      setError("Failed to load workouts");
    } finally {
      setLoading(false);
    }
  };

  const handleAddWorkout = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError('');

    const payload = {
      date: new Date(newWorkout.date).toISOString(),
      duration: parseInt(newWorkout.duration),
      notes: newWorkout.notes,
      userId: user.id
    };

    console.log('Sending workout payload:', payload);

    try {
      if (editingId) {
        await api.workouts.update(editingId, payload);
      } else {
        await api.workouts.create(user.id, payload);
      }

      setShowForm(false);
      setEditingId(null);
      setNewWorkout({
        date: new Date().toISOString().slice(0, 16),
        duration: '',
        notes: ''
      });

      await fetchWorkouts();
    } catch (err) {
      console.error('Failed to save workout:', err);
      setError("Failed to save workout");
    } finally {
      setSubmitting(false);
    }
  };

  const handleEdit = (workout) => {
    setEditingId(workout.id);
    setNewWorkout({
      date: new Date(workout.date).toISOString().slice(0, 16),
      duration: workout.duration,
      notes: workout.notes || ''
    });
    setShowForm(true);
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this workout?')) {
      try {
        await api.workouts.delete(id);
        await fetchWorkouts();
      } catch (err) {
        setError("Failed to delete workout");
        console.log("Error:" + err + " ID: " + id);
      }
    }
  };

  const cancelEdit = () => {
    setShowForm(false);
    setEditingId(null);
    setNewWorkout({
      date: new Date().toISOString().slice(0, 16),
      duration: '',
      notes: ''
    });
    setError('');
  };

  const getSortedWorkouts = () => {
    let sorted = [...workouts];

    sorted.sort((a, b) => {
      switch (sortBy) {
        case 'date-desc':
          return new Date(b.date) - new Date(a.date);
        case 'date-asc':
          return new Date(a.date) - new Date(b.date);
        case 'duration-desc':
          return b.duration - a.duration;
        case 'duration-asc':
          return a.duration - b.duration;
        default:
          return 0;
      }
    });

    return sorted;
  };

  const getTotalStats = () => {
    const total = workouts.reduce((acc, w) => acc + parseInt(w.duration || 0), 0);
    return {
      count: workouts.length,
      totalMinutes: total,
      totalHours: (total / 60).toFixed(1)
    };
  };

  const stats = getTotalStats();
  const sortedWorkouts = getSortedWorkouts();

  return (
    <div className="workouts-page">
      <div className="page-header">
        <div>
          <h1>Your <span className="highlight">Workouts</span></h1>
          <p className="page-subtitle">Track your fitness journey</p>
        </div>
        <button 
          className="btn btn-primary" 
          onClick={() => showForm ? cancelEdit() : setShowForm(true)}
        >
          {showForm ? <><i className="fas fa-times"></i> Cancel</> : <><i className="fas fa-plus"></i> Log Workout</>}
        </button>
      </div>

      {/* Stats Overview */}
      {workouts.length > 0 && (
        <div className="stats-grid">
          <div className="stat-card">
            <div className="stat-icon">
              <i className="fas fa-dumbbell"></i>
            </div>
            <div className="stat-content">
              <div className="stat-value">{stats.count}</div>
              <div className="stat-label">Total Workouts</div>
            </div>
          </div>
          <div className="stat-card">
            <div className="stat-icon">
              <i className="fas fa-clock"></i>
            </div>
            <div className="stat-content">
              <div className="stat-value">{stats.totalMinutes}</div>
              <div className="stat-label">Minutes Trained</div>
            </div>
          </div>
          <div className="stat-card">
            <div className="stat-icon">
              <i className="fas fa-fire"></i>
            </div>
            <div className="stat-content">
              <div className="stat-value">{stats.totalHours}</div>
              <div className="stat-label">Hours Total</div>
            </div>
          </div>
        </div>
      )}

      {error && (
        <div className="error-banner">
          <i className="fas fa-exclamation-triangle"></i> {error}
        </div>
      )}

      {showForm && (
        <form className="workout-form card" onSubmit={handleAddWorkout}>
          <h3 className="form-title">
            {editingId ? 'Edit Workout' : 'New Workout Session'}
          </h3>
          
          <div className="form-row">
            <div className="input-group">
              <label><i className="fas fa-calendar-alt"></i> Date & Time</label>
              <input 
                type="datetime-local" 
                value={newWorkout.date}
                onChange={(e) => setNewWorkout({...newWorkout, date: e.target.value})}
                required 
              />
            </div>
            <div className="input-group">
              <label><i className="fas fa-stopwatch"></i> Duration (minutes)</label>
              <input 
                type="number" 
                min="1"
                max="600"
                value={newWorkout.duration}
                onChange={(e) => setNewWorkout({...newWorkout, duration: e.target.value})}
                placeholder="60"
                required 
              />
            </div>
          </div>

          <div className="input-group">
            <label><i className="fas fa-sticky-note"></i> Notes (optional)</label>
            <textarea 
              value={newWorkout.notes}
              onChange={(e) => setNewWorkout({...newWorkout, notes: e.target.value})}
              placeholder="How did it feel? What exercises did you do?"
              rows="3"
            />
          </div>
          
          <div className="form-actions">
            <button type="button" className="btn btn-secondary" onClick={cancelEdit}>
              <i className="fas fa-times"></i> Cancel
            </button>
            <button type="submit" className="btn btn-accent" disabled={submitting}>
              {submitting ? (
                <>
                  <span className="spinner-small"></span>
                  Saving...
                </>
              ) : (
                <><i className="fas fa-save"></i> {editingId ? 'Update' : 'Save'} Session</>
              )}
            </button>
          </div>
        </form>
      )}

      {/* Sort Only */}
      {workouts.length > 0 && (
        <div className="controls-bar">
          <div className="filter-group">
            <label><i className="fas fa-sort"></i> Sort:</label>
            <select value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
              <option value="date-desc">Newest First</option>
              <option value="date-asc">Oldest First</option>
              <option value="duration-desc">Longest First</option>
              <option value="duration-asc">Shortest First</option>
            </select>
          </div>
        </div>
      )}

      <div className="workout-list">
        {loading ? (
          <div className="loading-state">
            <div className="spinner"></div>
            <p>Loading workouts...</p>
          </div>
        ) : workouts.length === 0 ? (
          <div className="empty-state">
            <div className="empty-icon">
              <i className="fas fa-dumbbell"></i>
            </div>
            <h3>No workouts logged yet</h3>
            <p>Start your fitness journey by logging your first workout!</p>
            {!showForm && (
              <button className="btn btn-accent" onClick={() => setShowForm(true)}>
                <i className="fas fa-plus"></i> Log Your First Workout
              </button>
            )}
          </div>
        ) : (
          sortedWorkouts.map((w) => (
            <div key={w.id} className="workout-card card">
              <div className="workout-main">
                <div className="card-info">
                  <div className="workout-header">
                    <span className="workout-date">
                      <i className="fas fa-calendar-day"></i> {new Date(w.date).toLocaleDateString('en-US', { 
                        weekday: 'short', 
                        month: 'short', 
                        day: 'numeric',
                        year: 'numeric'
                      })}
                    </span>
                    <span className="workout-time">
                      <i className="fas fa-clock"></i> {new Date(w.date).toLocaleTimeString('en-US', { 
                        hour: '2-digit', 
                        minute: '2-digit'
                      })}
                    </span>
                  </div>
                  {w.notes && <p className="workout-notes">{w.notes}</p>}
                </div>
              </div>
              <div className="card-actions">
                <div className="card-stats">
                  <i className="fas fa-stopwatch"></i> {w.duration} min
                </div>
                <div className="action-buttons">
                  <button 
                    className="icon-btn edit-btn" 
                    onClick={() => handleEdit(w)}
                    title="Edit workout"
                  >
                    <i className="fas fa-edit"></i>
                  </button>
                  <button 
                    className="icon-btn delete-btn" 
                    onClick={() => handleDelete(w.id)}
                    title="Delete workout"
                  >
                    <i className="fas fa-trash-alt"></i>
                  </button>
                </div>
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
};

export default Workouts;