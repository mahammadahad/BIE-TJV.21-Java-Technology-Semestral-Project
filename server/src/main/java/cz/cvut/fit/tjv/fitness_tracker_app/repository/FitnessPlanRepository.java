package cz.cvut.fit.tjv.fitness_tracker_app.repository;

import cz.cvut.fit.tjv.fitness_tracker_app.entity.FitnessPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FitnessPlanRepository extends JpaRepository<FitnessPlan, Long> {

    /**
     * Find fitness plan by title
     */
    Optional<FitnessPlan> findByTitle(String title);

    /**
     * Find all fitness plans by level
     */
    List<FitnessPlan> findByLevel(String level);

    /**
     * Find fitness plans with title containing the search term (case-insensitive)
     */
    List<FitnessPlan> findByTitleContainingIgnoreCase(String searchTerm);

    /**
     * Find fitness plans by level and title containing search term
     */
    List<FitnessPlan> findByLevelAndTitleContainingIgnoreCase(String level, String searchTerm);

    /**
     * Find fitness plans that include a specific exercise
     */
    @Query("""
        SELECT DISTINCT fp
        FROM FitnessPlan fp
        JOIN fp.fitnessPlanExercises fpe
        WHERE fpe.exercise.id = :exerciseId
    """)
    List<FitnessPlan> findFitnessPlansByExerciseId(@Param("exerciseId") Long exerciseId);

    /**
     * Find fitness plans with a minimum number of exercises
     */
    @Query("""
        SELECT fp
        FROM FitnessPlan fp
        WHERE SIZE(fp.fitnessPlanExercises) >= :minExercises
    """)
    List<FitnessPlan> findFitnessPlansByMinExerciseCount(@Param("minExercises") int minExercises);

    /**
     * Get fitness plan with all exercises (fetch join to avoid N+1 problem)
     */
    @Query("""
        SELECT DISTINCT fp
        FROM FitnessPlan fp
        LEFT JOIN FETCH fp.fitnessPlanExercises fpe
        LEFT JOIN FETCH fpe.exercise
        WHERE fp.id = :id
    """)
    Optional<FitnessPlan> findByIdWithExercises(@Param("id") Long id);

    /**
     * Get all fitness plans with their exercises (fetch join)
     */
    @Query("""
        SELECT DISTINCT fp
        FROM FitnessPlan fp
        LEFT JOIN FETCH fp.fitnessPlanExercises fpe
        LEFT JOIN FETCH fpe.exercise
    """)
    List<FitnessPlan> findAllWithExercises();

    /**
     * Check if fitness plan title already exists
     */
    boolean existsByTitle(String title);

    /**
     * Count exercises in a fitness plan
     */
    @Query("""
        SELECT COUNT(fpe)
        FROM FitnessPlanExercise fpe
        WHERE fpe.fitnessPlan.id = :fitnessPlanId
    """)
    Long countExercisesInPlan(@Param("fitnessPlanId") Long fitnessPlanId);
}