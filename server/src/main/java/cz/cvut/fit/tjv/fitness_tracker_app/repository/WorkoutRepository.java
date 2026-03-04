package cz.cvut.fit.tjv.fitness_tracker_app.repository;

import cz.cvut.fit.tjv.fitness_tracker_app.dto.ExerciseSummary;
import cz.cvut.fit.tjv.fitness_tracker_app.entity.Workout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {

    /* ===== BASIC QUERIES ===== */

    List<Workout> findByUserId(Long userId);

    long countByUserId(Long userId);

    void deleteByUserId(Long userId);

    List<Workout> findByDateAfter(LocalDateTime date);

    List<Workout> findByDurationGreaterThanEqual(Double minDuration);

    List<Workout> findByUserIdAndDateBetween(Long userId, LocalDateTime start, LocalDateTime end);

    /* ===== COMPLEX QUERIES ===== */

    @Query("""
           SELECT SUM(w.duration)
           FROM Workout w
           WHERE w.user.id = :userId
           """)
    Double getTotalDurationByUserId(@Param("userId") Long userId);

    @Query("""
           SELECT w
           FROM Workout w
           WHERE w.user.id = :userId
             AND w.date >= :fromDate
           ORDER BY w.date DESC
           """)
    List<Workout> findRecentWorkoutsByUserId(@Param("userId") Long userId,
                                             @Param("fromDate") LocalDateTime fromDate);

    @Query("""
           SELECT w.user.id, COUNT(w)
           FROM Workout w
           GROUP BY w.user.id
           HAVING COUNT(w) >= :minWorkouts
           ORDER BY COUNT(w) DESC
           """)
    List<Object[]> findUsersWithMostWorkouts(@Param("minWorkouts") long minWorkouts);

    /**
     * COMPLEX JPQL QUERY - Exercise Summary with Calories Calculation
     *
     * This query retrieves all exercises performed by a user within a given date range,
     * calculates the total calories burned per exercise, and groups results by exercise name.
     *
     * The calculation: SUM(durationMinutes × caloriesBurnedPerMinute)
     *
     * Joins:
     * - Workout → WorkoutExercise (w.exercises)
     * - WorkoutExercise → Exercise (we.exercise)
     *
     * @param userId The ID of the user
     * @param fromDate The start date (typically 7 days ago for recent summary)
     * @return List of ExerciseSummary DTOs containing exercise name and total calories burned
     */
    @Query("""
    SELECT new cz.cvut.fit.tjv.fitness_tracker_app.dto.ExerciseSummary(
        e.name, 
        CAST(SUM(we.durationMinutes * e.caloriesBurnedPerMinute) AS double)
    )
    FROM Workout w
    JOIN w.exercises we
    JOIN we.exercise e
    WHERE w.user.id = :userId 
    AND w.date >= :fromDate
    GROUP BY e.name
    ORDER BY e.name
""")
    List<ExerciseSummary> findRecentExerciseSummary(
            @Param("userId") Long userId,
            @Param("fromDate") LocalDateTime fromDate
    );

    /**
     * Alternative query: Get exercise summary with total duration (without calories)
     */
    @Query("""
        SELECT e.name, SUM(we.durationMinutes)
        FROM Workout w
        JOIN w.exercises we
        JOIN we.exercise e
        WHERE w.user.id = :userId 
        AND w.date >= :fromDate
        GROUP BY e.name
        ORDER BY SUM(we.durationMinutes) DESC
    """)
    List<Object[]> findExerciseDurationSummary(
            @Param("userId") Long userId,
            @Param("fromDate") LocalDateTime fromDate
    );

    /**
     * Get total calories burned by user in a date range
     */
    @Query("""
        SELECT SUM(we.durationMinutes * e.caloriesBurnedPerMinute)
        FROM Workout w
        JOIN w.exercises we
        JOIN we.exercise e
        WHERE w.user.id = :userId 
        AND w.date >= :fromDate
        AND w.date <= :toDate
    """)
    Double getTotalCaloriesBurnedByUser(
            @Param("userId") Long userId,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    /**
     * Get most popular exercises (by frequency) in a date range
     */
    @Query("""
        SELECT e.name, COUNT(we)
        FROM Workout w
        JOIN w.exercises we
        JOIN we.exercise e
        WHERE w.date >= :fromDate
        GROUP BY e.name
        ORDER BY COUNT(we) DESC
    """)
    List<Object[]> findMostPopularExercises(@Param("fromDate") LocalDateTime fromDate);
}