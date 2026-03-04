package cz.cvut.fit.tjv.fitness_tracker_app.service;

import cz.cvut.fit.tjv.fitness_tracker_app.dto.ExerciseSummary;
import cz.cvut.fit.tjv.fitness_tracker_app.entity.User;
import cz.cvut.fit.tjv.fitness_tracker_app.entity.Workout;
import cz.cvut.fit.tjv.fitness_tracker_app.repository.UserRepository;
import cz.cvut.fit.tjv.fitness_tracker_app.repository.WorkoutRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class WorkoutService {

    @Autowired private WorkoutRepository workoutRepository;
    @Autowired private UserRepository userRepository;

    /* ========== READ ========== */

    @Transactional(readOnly = true)
    public List<Workout> getAllWorkouts() {
        return workoutRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Workout> getWorkoutById(Long id) {
        return workoutRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Workout> getWorkoutsByUserId(Long userId) {
        return workoutRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Workout> getWorkoutsByUserIdAndDateRange(Long userId, LocalDateTime start, LocalDateTime end) {
        return workoutRepository.findByUserIdAndDateBetween(userId, start, end);
    }

    @Transactional(readOnly = true)
    public List<Workout> getWorkoutsAfterDate(LocalDateTime date) {
        return workoutRepository.findByDateAfter(date);
    }

    @Transactional(readOnly = true)
    public List<Workout> getWorkoutsByMinDuration(Double min) {
        return workoutRepository.findByDurationGreaterThanEqual(min);
    }

    @Transactional(readOnly = true)
    public Double getTotalDurationByUserId(Long userId) {
        return workoutRepository.getTotalDurationByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Workout> getRecentWorkouts(Long userId, int daysAgo) {
        return workoutRepository.findRecentWorkoutsByUserId(
                userId, LocalDateTime.now().minusDays(daysAgo));
    }

    @Transactional(readOnly = true)
    public List<Object[]> getUsersWithMostWorkouts(long minWorkouts) {
        return workoutRepository.findUsersWithMostWorkouts(minWorkouts);
    }

    @Transactional(readOnly = true)
    public long countWorkoutsByUserId(Long userId) {
        return workoutRepository.countByUserId(userId);
    }

    /* ========== COMPLEX QUERY - EXERCISE SUMMARY ========== */

    /**
     * Get exercise summary for a user in the last 7 days
     * Returns total calories burned per exercise
     *
     * This is the MAIN COMPLEX JPQL QUERY for the project requirement
     */
    @Transactional(readOnly = true)
    public List<ExerciseSummary> getRecentExerciseSummary(Long userId) {
        LocalDateTime fromDate = LocalDateTime.now().minusDays(7);
        return workoutRepository.findRecentExerciseSummary(userId, fromDate);
    }

    /**
     * Get exercise summary for a custom date range
     *
     * @param userId The user ID
     * @param daysAgo Number of days to look back
     */
    @Transactional(readOnly = true)
    public List<ExerciseSummary> getExerciseSummaryByDays(Long userId, int daysAgo) {
        LocalDateTime fromDate = LocalDateTime.now().minusDays(daysAgo);
        return workoutRepository.findRecentExerciseSummary(userId, fromDate);
    }

    /**
     * Get exercise summary between specific dates
     */
    @Transactional(readOnly = true)
    public List<ExerciseSummary> getExerciseSummaryByDateRange(Long userId, LocalDateTime fromDate) {
        return workoutRepository.findRecentExerciseSummary(userId, fromDate);
    }

    /**
     * Get total calories burned by user in a date range
     */
    @Transactional(readOnly = true)
    public Double getTotalCaloriesBurned(Long userId, LocalDateTime fromDate, LocalDateTime toDate) {
        Double total = workoutRepository.getTotalCaloriesBurnedByUser(userId, fromDate, toDate);
        return total != null ? total : 0.0;
    }

    /**
     * Get total calories burned by user in the last N days
     */
    @Transactional(readOnly = true)
    public Double getTotalCaloriesBurnedLastNDays(Long userId, int days) {
        LocalDateTime fromDate = LocalDateTime.now().minusDays(days);
        LocalDateTime toDate = LocalDateTime.now();
        return getTotalCaloriesBurned(userId, fromDate, toDate);
    }

    /**
     * Get exercise duration summary (without calories)
     */
    @Transactional(readOnly = true)
    public List<Object[]> getExerciseDurationSummary(Long userId, int daysAgo) {
        LocalDateTime fromDate = LocalDateTime.now().minusDays(daysAgo);
        return workoutRepository.findExerciseDurationSummary(userId, fromDate);
    }

    /**
     * Get most popular exercises in the last N days
     */
    @Transactional(readOnly = true)
    public List<Object[]> getMostPopularExercises(int daysAgo) {
        LocalDateTime fromDate = LocalDateTime.now().minusDays(daysAgo);
        return workoutRepository.findMostPopularExercises(fromDate);
    }

    /* ========== CREATE ========== */

    public Workout createWorkout(Workout workout, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        workout.setUser(user);
        if (workout.getDate() == null) workout.setDate(LocalDateTime.now());
        return workoutRepository.save(workout);
    }

    /* ========== UPDATE ========== */

    public Workout updateWorkout(Long id, Workout workoutDetails) {
        Workout workout = workoutRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workout not found"));
        if (workoutDetails.getDate() != null) workout.setDate(workoutDetails.getDate());
        if (workoutDetails.getDuration() != null) workout.setDuration(workoutDetails.getDuration());
        if (workoutDetails.getNotes() != null) workout.setNotes(workoutDetails.getNotes());
        return workoutRepository.save(workout);
    }

    /* ========== DELETE ========== */

    public void deleteWorkout(Long id) {
        if (!workoutRepository.existsById(id))
            throw new IllegalArgumentException("Workout not found");
        workoutRepository.deleteById(id);
    }

    public void deleteWorkoutsByUserId(Long userId) {
        workoutRepository.deleteByUserId(userId);
    }
}