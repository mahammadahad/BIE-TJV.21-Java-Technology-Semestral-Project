package cz.cvut.fit.tjv.fitness_tracker_app.service;

import cz.cvut.fit.tjv.fitness_tracker_app.entity.Exercise;
import cz.cvut.fit.tjv.fitness_tracker_app.entity.FitnessPlan;
import cz.cvut.fit.tjv.fitness_tracker_app.entity.FitnessPlanExercise;
import cz.cvut.fit.tjv.fitness_tracker_app.repository.ExerciseRepository;
import cz.cvut.fit.tjv.fitness_tracker_app.repository.FitnessPlanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FitnessPlanService {

    private final FitnessPlanRepository fitnessPlanRepository;
    private final ExerciseRepository exerciseRepository;

    @Autowired
    public FitnessPlanService(FitnessPlanRepository fitnessPlanRepository,
                              ExerciseRepository exerciseRepository) {
        this.fitnessPlanRepository = fitnessPlanRepository;
        this.exerciseRepository = exerciseRepository;
    }

    /**
     * Create a new fitness plan
     */
    public FitnessPlan createFitnessPlan(FitnessPlan fitnessPlan) {
        if (fitnessPlan.getId() != null) {
            throw new IllegalArgumentException("New fitness plan should not have an ID");
        }
        if (fitnessPlanRepository.existsByTitle(fitnessPlan.getTitle())) {
            throw new IllegalArgumentException("Fitness plan with title '" + fitnessPlan.getTitle() + "' already exists");
        }
        return fitnessPlanRepository.save(fitnessPlan);
    }



    /**
     * Get all fitness plans
     */
    @Transactional(readOnly = true)
    public List<FitnessPlan> getAllFitnessPlans() {
        return fitnessPlanRepository.findAll();
    }

    /**
     * Get all fitness plans with exercises loaded (to avoid N+1 problem)
     */
    @Transactional(readOnly = true)
    public List<FitnessPlan> getAllFitnessPlansWithExercises() {
        return fitnessPlanRepository.findAllWithExercises();
    }

    /**
     * Get fitness plan by ID
     */
    @Transactional(readOnly = true)
    public Optional<FitnessPlan> getFitnessPlanById(Long id) {
        return fitnessPlanRepository.findById(id);
    }

    /**
     * Get fitness plan by ID with exercises loaded
     */
    @Transactional(readOnly = true)
    public Optional<FitnessPlan> getFitnessPlanByIdWithExercises(Long id) {
        return fitnessPlanRepository.findByIdWithExercises(id);
    }

    /**
     * Get fitness plan by title
     */
    @Transactional(readOnly = true)
    public Optional<FitnessPlan> getFitnessPlanByTitle(String title) {
        return fitnessPlanRepository.findByTitle(title);
    }

    /**
     * Get fitness plans by level
     */
    @Transactional(readOnly = true)
    public List<FitnessPlan> getFitnessPlansByLevel(String level) {
        return fitnessPlanRepository.findByLevel(level);
    }

    /**
     * Search fitness plans by title (partial match)
     */
    @Transactional(readOnly = true)
    public List<FitnessPlan> searchFitnessPlansByTitle(String searchTerm) {
        return fitnessPlanRepository.findByTitleContainingIgnoreCase(searchTerm);
    }

    /**
     * Search fitness plans by level and title
     */
    @Transactional(readOnly = true)
    public List<FitnessPlan> searchFitnessPlansByLevelAndTitle(String level, String searchTerm) {
        return fitnessPlanRepository.findByLevelAndTitleContainingIgnoreCase(level, searchTerm);
    }

    /**
     * Get fitness plans containing a specific exercise
     */
    @Transactional(readOnly = true)
    public List<FitnessPlan> getFitnessPlansByExerciseId(Long exerciseId) {
        return fitnessPlanRepository.findFitnessPlansByExerciseId(exerciseId);
    }

    /**
     * Get fitness plans with minimum number of exercises
     */
    @Transactional(readOnly = true)
    public List<FitnessPlan> getFitnessPlansByMinExerciseCount(int minExercises) {
        return fitnessPlanRepository.findFitnessPlansByMinExerciseCount(minExercises);
    }

    /**
     * Update an existing fitness plan
     */
    public FitnessPlan updateFitnessPlan(Long id, FitnessPlan updatedFitnessPlan) {
        FitnessPlan existingPlan = fitnessPlanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Fitness plan not found with id: " + id));

        // Check if title is being changed to an existing title
        if (!existingPlan.getTitle().equals(updatedFitnessPlan.getTitle())
                && fitnessPlanRepository.existsByTitle(updatedFitnessPlan.getTitle())) {
            throw new IllegalArgumentException("Fitness plan with title '" + updatedFitnessPlan.getTitle() + "' already exists");
        }

        existingPlan.setTitle(updatedFitnessPlan.getTitle());
        existingPlan.setDescription(updatedFitnessPlan.getDescription());
        existingPlan.setLevel(updatedFitnessPlan.getLevel());

        return fitnessPlanRepository.save(existingPlan);
    }

    /**
     * Partially update a fitness plan (only non-null fields)
     */
    public FitnessPlan partialUpdateFitnessPlan(Long id, FitnessPlan partialFitnessPlan) {
        FitnessPlan existingPlan = fitnessPlanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Fitness plan not found with id: " + id));

        if (partialFitnessPlan.getTitle() != null) {
            if (!existingPlan.getTitle().equals(partialFitnessPlan.getTitle())
                    && fitnessPlanRepository.existsByTitle(partialFitnessPlan.getTitle())) {
                throw new IllegalArgumentException("Fitness plan with title '" + partialFitnessPlan.getTitle() + "' already exists");
            }
            existingPlan.setTitle(partialFitnessPlan.getTitle());
        }
        if (partialFitnessPlan.getDescription() != null) {
            existingPlan.setDescription(partialFitnessPlan.getDescription());
        }
        if (partialFitnessPlan.getLevel() != null) {
            existingPlan.setLevel(partialFitnessPlan.getLevel());
        }

        return fitnessPlanRepository.save(existingPlan);
    }

    /**
     * Delete a fitness plan by ID
     */
    public void deleteFitnessPlan(Long id) {
        if (!fitnessPlanRepository.existsById(id)) {
            throw new IllegalArgumentException("Fitness plan not found with id: " + id);
        }
        fitnessPlanRepository.deleteById(id);
    }

    /**
     * Add exercise to fitness plan
     */
    public FitnessPlan addExerciseToFitnessPlan(Long fitnessPlanId, Long exerciseId, Integer sets, Integer reps) {
        FitnessPlan fitnessPlan = fitnessPlanRepository.findById(fitnessPlanId)
                .orElseThrow(() -> new IllegalArgumentException("Fitness plan not found with id: " + fitnessPlanId));

        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new IllegalArgumentException("Exercise not found with id: " + exerciseId));

        // Check if exercise is already in the plan
        boolean alreadyExists = fitnessPlan.getFitnessPlanExercises().stream()
                .anyMatch(fpe -> fpe.getExercise().getId().equals(exerciseId));

        if (alreadyExists) {
            throw new IllegalArgumentException("Exercise already exists in this fitness plan");
        }

        FitnessPlanExercise fitnessPlanExercise = new FitnessPlanExercise();
        fitnessPlanExercise.setFitnessPlan(fitnessPlan);
        fitnessPlanExercise.setExercise(exercise);
        fitnessPlanExercise.setSets(sets);
        fitnessPlanExercise.setReps(reps);

        fitnessPlan.addFitnessPlanExercise(fitnessPlanExercise);

        return fitnessPlanRepository.save(fitnessPlan);
    }

    /**
     * Remove exercise from fitness plan
     */
    public FitnessPlan removeExerciseFromFitnessPlan(Long fitnessPlanId, Long exerciseId) {
        FitnessPlan fitnessPlan = fitnessPlanRepository.findById(fitnessPlanId)
                .orElseThrow(() -> new IllegalArgumentException("Fitness plan not found with id: " + fitnessPlanId));

        FitnessPlanExercise toRemove = fitnessPlan.getFitnessPlanExercises().stream()
                .filter(fpe -> fpe.getExercise().getId().equals(exerciseId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Exercise not found in this fitness plan"));

        fitnessPlan.removeFitnessPlanExercise(toRemove);

        return fitnessPlanRepository.save(fitnessPlan);
    }

    /**
     * Get exercise count in a fitness plan
     */
    @Transactional(readOnly = true)
    public Long getExerciseCountInPlan(Long fitnessPlanId) {
        return fitnessPlanRepository.countExercisesInPlan(fitnessPlanId);
    }

    /**
     * Check if fitness plan exists
     */
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return fitnessPlanRepository.existsById(id);
    }
}