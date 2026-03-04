import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api';
import './Plans.css';

const Plans = () => {
  const [plans, setPlans] = useState([]);
  const [level, setLevel] = useState('');
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const fetchPlans = async () => {
      setLoading(true);
      try {
        const data = await api.plans.getAll(level, search);
        setPlans(data || []);
      } catch (err) {
        console.error("Fetch failed:", err);
      } finally {
        setLoading(false);
      }
    };

    const timer = setTimeout(fetchPlans, 300);
    return () => clearTimeout(timer);
  }, [level, search]);

  return (
    <div className="plans-page">
      <header className="page-header">
        <h1>Fitness <span className="highlight">Plans</span></h1>
        
        <div className="filter-bar">
          <div className="search-input">
            <i className="fas fa-search"></i>
            <input 
              type="text" 
              placeholder="Search by title..." 
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>

          <div className="level-select">
            <i className="fas fa-layer-group"></i>
            <select 
              value={level}
              onChange={(e) => setLevel(e.target.value)}
            >
              <option value="">All Levels</option>
              <option value="beginner">Beginner</option>
              <option value="intermediate">Intermediate</option>
              <option value="advanced">Advanced</option>
            </select>
          </div>
        </div>
      </header>

      {loading ? (
        <div className="spinner-container">
          <div className="spinner"></div>
          <p>Filtering plans...</p>
        </div>
      ) : (
        <div className="plans-grid">
          {plans.map(plan => (
            <div key={plan.id} className="plan-card">
              <div className="plan-card-header">
                <h3>{plan.title}</h3>
                {plan.level && (
                  <span className={`level-badge ${plan.level.toLowerCase()}`}>
                    {plan.level}
                  </span>
                )}
              </div>
              
              {plan.exercises && (
                <p className="exercise-count">
                  <i className="fas fa-dumbbell"></i> {plan.exercises.length} Exercises
                </p>
              )}

              <Link to={`/plans/${plan.id}`} className="btn-view-exercises">
                <i className="fas fa-eye"></i> View Exercises
              </Link>
            </div>
          ))}
          
          {plans.length === 0 && !loading && (
            <div className="no-results">
              <i className="fas fa-search-minus"></i>
              <p>No plans match your current filters.</p>
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default Plans;