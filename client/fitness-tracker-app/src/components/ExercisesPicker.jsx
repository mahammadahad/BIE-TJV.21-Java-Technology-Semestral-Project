import React, { useState, useEffect } from 'react';
import { api } from '../api';
import './ExercisePicker.css';

const ExercisePicker = ({ onAdd }) => {
  const [exercises, setExercises] = useState([]);
  const [selectedId, setSelectedId] = useState('');
  const [metrics, setMetrics] = useState({ sets: 0, reps: 0, durationMinutes: 0 });

  useEffect(() => {
    api.exercises.getAll().then(setExercises).catch(console.error);
  }, []);

  const handleAdd = (e) => {
    e.preventDefault();
    if (!selectedId) return;
    const exercise = exercises.find(ex => ex.id === parseInt(selectedId));
    onAdd({ exercise, ...metrics });
    // Reset form
    setMetrics({ sets: 0, reps: 0, durationMinutes: 0 });
  };

  return (
    <form className="exercise-picker card" onSubmit={handleAdd}>
      <div className="input-group">
        <label>Select Exercise</label>
        <select value={selectedId} onChange={(e) => setSelectedId(e.target.value)} required>
          <option value="">-- Choose Movement --</option>
          {exercises.map(ex => (
            <option key={ex.id} value={ex.id}>{ex.name}</option>
          ))}
        </select>
      </div>

      <div className="metrics-grid">
        <div className="input-group">
          <label>Sets</label>
          <input type="number" value={metrics.sets} onChange={(e) => setMetrics({...metrics, sets: parseInt(e.target.value)})} />
        </div>
        <div className="input-group">
          <label>Reps</label>
          <input type="number" value={metrics.reps} onChange={(e) => setMetrics({...metrics, reps: parseInt(e.target.value)})} />
        </div>
      </div>
      <button type="submit" className="btn btn-secondary">Add to Session</button>
    </form>
  );
};

export default ExercisePicker;