package cz.cvut.fit.tjv.fitness_tracker_app.repository;

import cz.cvut.fit.tjv.fitness_tracker_app.entity.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

    /**
     * Find exercise by name
     */
    Optional<Exercise> findByName(String name);

    /**
     * Find all exercises with name containing the search term (case-insensitive)
     */
    List<Exercise> findByNameContainingIgnoreCase(String searchTerm);

    /**
     * Find all exercises with description containing the search term (case-insensitive)
     */
    List<Exercise> findByDescriptionContainingIgnoreCase(String searchTerm);

    /**
     * Find exercises by calories burned per minute greater than or equal to threshold
     */
    List<Exercise> findByCaloriesBurnedPerMinuteGreaterThanEqual(Double threshold);

    /**
     * Find exercises by calories burned per minute between min and max
     */
    List<Exercise> findByCaloriesBurnedPerMinuteBetween(Double min, Double max);

    /**
     * Find exercises in a specific fitness plan
     */
    @Query("""
        SELECT e
        FROM Exercise e
        JOIN e.fitnessPlanExercises fpe
        WHERE fpe.fitnessPlan.id = :fitnessPlanId
    """)
    List<Exercise> findExercisesByFitnessPlanId(@Param("fitnessPlanId") Long fitnessPlanId);

    /**
     * Check if exercise name already exists (for validation)
     */
    boolean existsByName(String name);

    /**
     * Get exercises that are part of fitness plans
     */
    @Query("""
        SELECT DISTINCT e
        FROM Exercise e
        JOIN e.fitnessPlanExercises fpe
    """)
    List<Exercise> findExercisesInFitnessPlans();
}
