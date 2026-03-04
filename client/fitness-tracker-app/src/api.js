const BASE_URL = 'http://localhost:8081/api'; 

const handleResponse = async (response) => {
  if (!response.ok) {
    const errorData = await response.json().catch(() => ({}));
    throw new Error(errorData.message || `Server Error: ${response.status}`);
  }
  if (response.status === 204) return null;
  return response.json();
};

export const api = {
  // --- USER OPERATIONS ---
  users: {
    create: (userData) => 
      fetch(`${BASE_URL}/users`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(userData),
      }).then(handleResponse),

    getByUsername: (username) => 
      fetch(`${BASE_URL}/users/username/${username}`).then(handleResponse),

    getById: (id) => 
      fetch(`${BASE_URL}/users/${id}`).then(handleResponse),
      
    getStats: (userId) => 
      Promise.all([
        fetch(`${BASE_URL}/workouts/user/${userId}/count`).then(handleResponse),
        fetch(`${BASE_URL}/workouts/user/${userId}/total-duration`).then(handleResponse)
      ]),

    update: (id, userData) => 
      fetch(`${BASE_URL}/users/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(userData),
      }).then(handleResponse),
  },

  // --- WORKOUT OPERATIONS ---
  workouts: {
    getByUser: (userId) => 
      fetch(`${BASE_URL}/workouts/user/${userId}`).then(handleResponse),
    
    // Get exercises for a specific workout
    getExercises: (workoutId) => 
      fetch(`${BASE_URL}/workouts/${workoutId}/exercises`).then(handleResponse),
    
    // Create workout with exercises
    create: (userId, workoutData) => {
      const { type, exercises, ...rest } = workoutData;

      return fetch(`${BASE_URL}/workouts/user/${userId}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ...rest,
          workoutType: type,
          exercises: exercises || [] // Include exercises array
        }),
      }).then(handleResponse);
    },
    
    // Update workout with exercises
    update: (id, workoutData) => {
      const { type, exercises, ...rest } = workoutData;

      return fetch(`${BASE_URL}/workouts/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ...rest,
          workoutType: type,
          exercises: exercises || [] // Include exercises array
        }),
      }).then(handleResponse);
    },
    
    delete: (id) => 
      fetch(`${BASE_URL}/workouts/${id}`, {
        method: 'DELETE',
      }).then(handleResponse),
  },

  // --- FITNESS PLANS ---
  plans: {
    getAll: (level = '', search = '') => {
      const params = new URLSearchParams();
      
      if (level || search) {
        if (level) params.append('level', level);
        if (search) params.append('search', search);
      } else {
        params.append('withExercises', 'true');
      }

      const url = `${BASE_URL}/fitness-plans?${params.toString()}`;
      console.log("Requesting URL:", url);

      return fetch(url).then(async (res) => {
        if (!res.ok) throw new Error(`Server Error: ${res.status}`);
        return res.json();
      });
    },

    getById: (id) => 
      fetch(`${BASE_URL}/fitness-plans/${id}?withExercises=true`)
        .then(res => res.json()),
  },

  // --- EXERCISES ---
  exercises: {
    // Get all exercises
    getAll: () => 
      fetch(`${BASE_URL}/exercises`).then(handleResponse),
    
    // Get exercise by ID
    getById: (id) => 
      fetch(`${BASE_URL}/exercises/${id}`).then(handleResponse),
    
    // Search exercises by name
    searchByName: (keyword) => 
      fetch(`${BASE_URL}/exercises/search/by-name?keyword=${keyword}`).then(handleResponse),
    
    // Create new exercise (optional - for admin)
    create: (exerciseData) => 
      fetch(`${BASE_URL}/exercises`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(exerciseData),
      }).then(handleResponse),
  }
};