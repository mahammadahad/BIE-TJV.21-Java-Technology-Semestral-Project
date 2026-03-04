package cz.cvut.fit.tjv.fitness_tracker_app.service;

import cz.cvut.fit.tjv.fitness_tracker_app.entity.Exercise;
import cz.cvut.fit.tjv.fitness_tracker_app.repository.ExerciseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;

    @Autowired
    public ExerciseService(ExerciseRepository exerciseRepository) {
        this.exerciseRepository = exerciseRepository;
    }

    /**
     * Create a new exercise
     */
    public Exercise createExercise(Exercise exercise) {
        if (exercise.getName() == null || exercise.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Exercise name cannot be null or empty");
        }

        if (exerciseRepository.existsByName(exercise.getName())) {
            throw new IllegalArgumentException("Exercise with name '" + exercise.getName() + "' already exists");
        }

        return exerciseRepository.save(exercise);
    }

    /**
     * Get all exercises
     */
    @Transactional(readOnly = true)
    public List<Exercise> getAllExercises() {
        return exerciseRepository.findAll();
    }

    /**
     * Get exercise by ID
     */
    @Transactional(readOnly = true)
    public Optional<Exercise> getExerciseById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Exercise ID cannot be null");
        }
        return exerciseRepository.findById(id);
    }

    /**
     * Get exercise by ID or throw exception
     */
    @Transactional(readOnly = true)
    public Exercise getExerciseByIdOrThrow(Long id) {
        return getExerciseById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exercise not found with ID: " + id));
    }

    /**
     * Find exercise by name
     */
    @Transactional(readOnly = true)
    public Optional<Exercise> getExerciseByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Exercise name cannot be null or empty");
        }
        return exerciseRepository.findByName(name);
    }

    /**
     * Search exercises by name
     */
    @Transactional(readOnly = true)
    public List<Exercise> searchExercisesByName(String searchTerm) {
        if (searchTerm == null) {
            searchTerm = "";
        }
        return exerciseRepository.findByNameContainingIgnoreCase(searchTerm);
    }

    /**
     * Search exercises by description
     */
    @Transactional(readOnly = true)
    public List<Exercise> searchExercisesByDescription(String searchTerm) {
        if (searchTerm == null) {
            searchTerm = "";
        }
        return exerciseRepository.findByDescriptionContainingIgnoreCase(searchTerm);
    }

    /**
     * Find exercises by minimum calories burned per minute
     */
    @Transactional(readOnly = true)
    public List<Exercise> findExercisesByMinimumCalories(Double threshold) {
        if (threshold == null || threshold < 0) {
            throw new IllegalArgumentException("Calorie threshold must be non-negative");
        }
        return exerciseRepository.findByCaloriesBurnedPerMinuteGreaterThanEqual(threshold);
    }

    /**
     * Find exercises by calorie range
     */
    @Transactional(readOnly = true)
    public List<Exercise> findExercisesByCalorieRange(Double min, Double max) {
        if (min == null || max == null) {
            throw new IllegalArgumentException("Min and max calories cannot be null");
        }
        if (min < 0 || max < 0) {
            throw new IllegalArgumentException("Calorie values must be non-negative");
        }
        if (min > max) {
            throw new IllegalArgumentException("Min calories cannot be greater than max calories");
        }
        return exerciseRepository.findByCaloriesBurnedPerMinuteBetween(min, max);
    }

    /**
     * Get exercises for a specific fitness plan
     */
    @Transactional(readOnly = true)
    public List<Exercise> getExercisesByFitnessPlanId(Long fitnessPlanId) {
        if (fitnessPlanId == null) {
            throw new IllegalArgumentException("Fitness plan ID cannot be null");
        }
        return exerciseRepository.findExercisesByFitnessPlanId(fitnessPlanId);
    }

    /**
     * Get exercises that are part of any fitness plan
     */
    @Transactional(readOnly = true)
    public List<Exercise> getExercisesInFitnessPlans() {
        return exerciseRepository.findExercisesInFitnessPlans();
    }

    /**
     * Update an existing exercise
     */
    public Exercise updateExercise(Long id, Exercise updatedExercise) {
        Exercise existingExercise = getExerciseByIdOrThrow(id);

        if (updatedExercise.getName() != null && !updatedExercise.getName().trim().isEmpty()) {
            // Check if new name conflicts with another exercise
            if (!existingExercise.getName().equals(updatedExercise.getName())
                    && exerciseRepository.existsByName(updatedExercise.getName())) {
                throw new IllegalArgumentException("Exercise with name '" + updatedExercise.getName() + "' already exists");
            }
            existingExercise.setName(updatedExercise.getName());
        }

        if (updatedExercise.getDescription() != null) {
            existingExercise.setDescription(updatedExercise.getDescription());
        }

        if (updatedExercise.getCaloriesBurnedPerMinute() != null) {
            if (updatedExercise.getCaloriesBurnedPerMinute() < 0) {
                throw new IllegalArgumentException("Calories burned per minute cannot be negative");
            }
            existingExercise.setCaloriesBurnedPerMinute(updatedExercise.getCaloriesBurnedPerMinute());
        }

        return exerciseRepository.save(existingExercise);
    }

    /**
     * Delete an exercise by ID
     */
    public void deleteExercise(Long id) {
        Exercise exercise = getExerciseByIdOrThrow(id);

        // Check if exercise is used in any fitness plans
        if (!exercise.getFitnessPlanExercises().isEmpty()) {
            throw new IllegalStateException("Cannot delete exercise that is part of fitness plans. Remove it from all plans first.");
        }

        exerciseRepository.delete(exercise);
    }

    /**
     * Check if exercise exists by ID
     */
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        if (id == null) {
            return false;
        }
        return exerciseRepository.existsById(id);
    }

    /**
     * Check if exercise exists by name
     */
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        return exerciseRepository.existsByName(name);
    }

    /**
     * Count total exercises
     */
    @Transactional(readOnly = true)
    public long countExercises() {
        return exerciseRepository.count();
    }
}