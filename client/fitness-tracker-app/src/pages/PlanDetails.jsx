import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { api } from '../api';
import './PlanDetails.css';

const PlanDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [plan, setPlan] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchPlanDetails = async () => {
      try {
        const data = await api.plans.getById(id);
        setPlan(data);
      } catch (err) {
        console.error("Error fetching plan details:", err);
      } finally {
        setLoading(false);
      }
    };
    fetchPlanDetails();
  }, [id]);

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner"></div>
        <p>Loading plan details...</p>
      </div>
    );
  }

  if (!plan) {
    return (
      <div className="error-container">
        <i className="fas fa-exclamation-triangle"></i>
        <h2>Plan not found</h2>
        <button className="btn-primary" onClick={() => navigate('/plans')}>
          Back to Plans
        </button>
      </div>
    );
  }

  const totalCalories = plan.exercises?.reduce(
    (sum, ex) => sum + (ex.caloriesBurnedPerMinute || 0) * 10, 
    0
  ) || 0;

  return (
    <div className="plan-details-page">
      <button className="btn-back" onClick={() => navigate('/plans')}>
        <i className="fas fa-arrow-left"></i> Back to Plans
      </button>

      <div className="plan-header-card">
        <div className="plan-header-top">
          <div>
            <h1 className="plan-title">{plan.title}</h1>
            <p className="plan-description">{plan.description}</p>
          </div>
          {plan.level && (
            <span className={`level-badge-large ${plan.level.toLowerCase()}`}>
              {plan.level}
            </span>
          )}
        </div>

        <div className="plan-stats">
          <div className="stat-item">
            <i className="fas fa-dumbbell"></i>
            <div className="stat-content">
              <span className="stat-value">{plan.exercises?.length || 0}</span>
              <span className="stat-label">Exercises</span>
            </div>
          </div>
          <div className="stat-divider"></div>
          <div className="stat-item">
            <i className="fas fa-fire"></i>
            <div className="stat-content">
              <span className="stat-value">~{totalCalories}</span>
              <span className="stat-label">Total Calories</span>
            </div>
          </div>
          <div className="stat-divider"></div>
          <div className="stat-item">
            <i className="fas fa-clock"></i>
            <div className="stat-content">
              <span className="stat-value">{(plan.exercises?.length || 0) * 10}</span>
              <span className="stat-label">Minutes</span>
            </div>
          </div>
        </div>
      </div>

      <section className="exercise-section">
        <div className="section-header">
          <h2>Exercises</h2>
          <span className="exercise-count-badge">
            {plan.exercises?.length || 0} total
          </span>
        </div>

        <div className="exercise-grid">
          {plan.exercises?.map((fpe, index) => (
            <div key={fpe.id} className="exercise-card">
              <div className="exercise-number">{index + 1}</div>
              
              <div className="exercise-content">
                <h3 className="exercise-name">{fpe.name}</h3>
                <p className="exercise-description">{fpe.description}</p>
                
                
                <div className="exercise-footer">
                  <div className="calories-badge">
                    <i className="fas fa-fire"></i>
                    <span>{fpe.caloriesBurnedPerMinute} kcal/min</span>
                  </div>


                  
                  {fpe.duration && (
                    <div className="duration-badge">
                      <i className="fas fa-stopwatch"></i>
                      <span>{fpe.duration} min</span>
                    </div>
                  )}
                </div>
              </div>
            </div>
          ))}

          {(!plan.exercises || plan.exercises.length === 0) && (
            <div className="empty-state">
              <i className="fas fa-clipboard-list"></i>
              <h3>No exercises yet</h3>
              <p>This plan doesn't have any exercises added yet.</p>
            </div>
          )}
        </div>
      </section>
    </div>
  );
};

export default PlanDetails;