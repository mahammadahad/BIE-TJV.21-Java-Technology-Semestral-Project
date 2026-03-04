package cz.cvut.fit.tjv.fitness_tracker_app.controller;

import cz.cvut.fit.tjv.fitness_tracker_app.dto.ExerciseSummary;
import cz.cvut.fit.tjv.fitness_tracker_app.entity.Workout;
import cz.cvut.fit.tjv.fitness_tracker_app.service.WorkoutService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/workouts")
public class WorkoutController {

    @Autowired
    private WorkoutService workoutService;

    /**
     * GET /api/workouts - Get all workouts
     */
    @GetMapping
    public ResponseEntity<List<Workout>> getAllWorkouts() {
        List<Workout> workouts = workoutService.getAllWorkouts();
        return ResponseEntity.ok(workouts);
    }

    /**
     * GET /api/workouts/{id} - Get workout by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getWorkoutById(@PathVariable Long id) {
        Optional<Workout> workout = workoutService.getWorkoutById(id);
        if (workout.isPresent()) {
            return ResponseEntity.ok(workout.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Workout not found with id: " + id));
        }
    }

    /**
     * GET /api/workouts/user/{userId} - Get all workouts for a user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Workout>> getWorkoutsByUserId(@PathVariable Long userId) {
        List<Workout> workouts = workoutService.getWorkoutsByUserId(userId);
        return ResponseEntity.ok(workouts);
    }

    /**
     * POST /api/workouts/user/{userId} - Create a new workout for a user
     */
    @PostMapping("/user/{userId}")
    public ResponseEntity<?> createWorkout(
            @PathVariable Long userId,
            @RequestBody Workout workout) {
        try {
            System.out.println("DEBUG: Received request to create workout for user: " + userId);
            System.out.println("DEBUG: Workout data: " + workout);

            Workout createdWorkout = workoutService.createWorkout(workout, userId);

            System.out.println("DEBUG: Successfully created workout: " + createdWorkout);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdWorkout);

        } catch (IllegalArgumentException e) {
            System.err.println("ERROR: IllegalArgumentException - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));

        } catch (RuntimeException e) {
            System.err.println("ERROR: RuntimeException - " + e.getMessage());
            e.printStackTrace();

            // Check if it's a user not found error
            if (e.getMessage() != null && e.getMessage().contains("User not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", e.getMessage()));
            }

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred: " + e.getMessage()));

        } catch (Exception e) {
            System.err.println("ERROR: Unexpected exception - " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An unexpected error occurred: " + e.getMessage()));
        }
    }

    /**
     * PUT /api/workouts/{id} - Update an existing workout
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateWorkout(
            @PathVariable Long id,
            @RequestBody Workout workout) {
        try {
            Workout updatedWorkout = workoutService.updateWorkout(id, workout);
            return ResponseEntity.ok(updatedWorkout);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Workout not found with id: " + id));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred while updating workout: " + e.getMessage()));
        }
    }

    /**
     * DELETE /api/workouts/{id} - Delete a workout
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteWorkout(@PathVariable Long id) {
        try {
            workoutService.deleteWorkout(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred while deleting workout: " + e.getMessage()));
        }
    }

    /**
     * GET /api/workouts/user/{userId}/date-range
     * Get workouts for a user within a date range
     * Example: /api/workouts/user/1/date-range?startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59
     */
    @GetMapping("/user/{userId}/date-range")
    public ResponseEntity<?> getWorkoutsByDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        if (startDate.isAfter(endDate)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Start date must be before end date"));
        }

        List<Workout> workouts = workoutService.getWorkoutsByUserIdAndDateRange(userId, startDate, endDate);
        return ResponseEntity.ok(workouts);
    }

    /**
     * GET /api/workouts/search/after-date?date=2024-01-01T00:00:00
     * Get all workouts after a specific date
     */
    @GetMapping("/search/after-date")
    public ResponseEntity<List<Workout>> getWorkoutsAfterDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        List<Workout> workouts = workoutService.getWorkoutsAfterDate(date);
        return ResponseEntity.ok(workouts);
    }

    /**
     * GET /api/workouts/search/by-duration?minDuration=30
     * Get workouts with minimum duration
     */
    @GetMapping("/search/by-duration")
    public ResponseEntity<?> getWorkoutsByMinDuration(
            @RequestParam Double minDuration) {

        if (minDuration < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "minDuration must be non-negative"));
        }

        List<Workout> workouts = workoutService.getWorkoutsByMinDuration(minDuration);
        return ResponseEntity.ok(workouts);
    }

    /**
     * GET /api/workouts/user/{userId}/total-duration
     * COMPLEX QUERY: Get total workout duration for a user
     */
    @GetMapping("/user/{userId}/total-duration")
    public ResponseEntity<Map<String, Object>> getTotalDuration(@PathVariable Long userId) {
        Double totalDuration = workoutService.getTotalDurationByUserId(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("totalDuration", totalDuration != null ? totalDuration : 0.0);
        response.put("unit", "minutes");

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/workouts/user/{userId}/recent?days=7
     * COMPLEX QUERY: Get recent workouts (last N days)
     */
    @GetMapping("/user/{userId}/recent")
    public ResponseEntity<?> getRecentWorkouts(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "7") int days) {

        if (days < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "days must be non-negative"));
        }

        List<Workout> workouts = workoutService.getRecentWorkouts(userId, days);
        return ResponseEntity.ok(workouts);
    }

    /**
     * GET /api/workouts/leaderboard?minWorkouts=5
     * COMPLEX QUERY: Get users with most workouts (leaderboard)
     */
    @GetMapping("/leaderboard")
    public ResponseEntity<?> getLeaderboard(
            @RequestParam(defaultValue = "1") long minWorkouts) {

        if (minWorkouts < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "minWorkouts must be non-negative"));
        }

        List<Object[]> results = workoutService.getUsersWithMostWorkouts(minWorkouts);

        List<Map<String, Object>> leaderboard = results.stream()
                .map(result -> {
                    Map<String, Object> entry = new HashMap<>();
                    entry.put("userId", result[0]);
                    entry.put("workoutCount", result[1]);
                    return entry;
                })
                .toList();

        return ResponseEntity.ok(leaderboard);
    }

    /**
     * GET /api/workouts/user/{userId}/count
     * Count workouts for a user
     */
    @GetMapping("/user/{userId}/count")
    public ResponseEntity<Map<String, Object>> countWorkouts(@PathVariable Long userId) {
        long count = workoutService.countWorkoutsByUserId(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("workoutCount", count);

        return ResponseEntity.ok(response);
    }

    /**
     * DELETE /api/workouts/user/{userId}
     * Delete all workouts for a user
     */
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> deleteWorkoutsByUserId(@PathVariable Long userId) {
        workoutService.deleteWorkoutsByUserId(userId);
        return ResponseEntity.noContent().build();
    }

    /* ========== COMPLEX JPQL QUERY ENDPOINTS - EXERCISE SUMMARY ========== */

    /**
     * GET /api/workouts/user/{userId}/exercise-summary
     * MAIN COMPLEX QUERY: Get exercise summary for last 7 days
     * Returns total calories burned per exercise
     *
     * Example response:
     * [
     *   {"exerciseName": "Push-ups", "totalCaloriesBurned": 150.0},
     *   {"exerciseName": "Running", "totalCaloriesBurned": 200.0}
     * ]
     */
    @GetMapping("/user/{userId}/exercise-summary")
    public ResponseEntity<List<ExerciseSummary>> getExerciseSummary(@PathVariable Long userId) {
        List<ExerciseSummary> summary = workoutService.getRecentExerciseSummary(userId);
        return ResponseEntity.ok(summary);
    }

    /**
     * GET /api/workouts/user/{userId}/exercise-summary/custom?days=30
     * COMPLEX QUERY: Get exercise summary for custom number of days
     *
     * Example: /api/workouts/user/1/exercise-summary/custom?days=30
     */
    @GetMapping("/user/{userId}/exercise-summary/custom")
    public ResponseEntity<?> getExerciseSummaryCustomDays(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "7") int days) {

        if (days < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "days must be non-negative"));
        }

        List<ExerciseSummary> summary = workoutService.getExerciseSummaryByDays(userId, days);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("days", days);
        response.put("exercises", summary);

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/workouts/user/{userId}/exercise-summary/range?fromDate=2024-01-01T00:00:00
     * COMPLEX QUERY: Get exercise summary from specific date
     *
     * Example: /api/workouts/user/1/exercise-summary/range?fromDate=2024-01-01T00:00:00
     */
    @GetMapping("/user/{userId}/exercise-summary/range")
    public ResponseEntity<?> getExerciseSummaryDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate) {

        List<ExerciseSummary> summary = workoutService.getExerciseSummaryByDateRange(userId, fromDate);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("fromDate", fromDate);
        response.put("toDate", LocalDateTime.now());
        response.put("exercises", summary);

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/workouts/user/{userId}/total-calories?days=7
     * COMPLEX QUERY: Get total calories burned in last N days
     *
     * Example: /api/workouts/user/1/total-calories?days=7
     */
    @GetMapping("/user/{userId}/total-calories")
    public ResponseEntity<?> getTotalCalories(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "7") int days) {

        if (days < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "days must be non-negative"));
        }

        Double totalCalories = workoutService.getTotalCaloriesBurnedLastNDays(userId, days);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("days", days);
        response.put("totalCalories", totalCalories);
        response.put("unit", "calories");

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/workouts/user/{userId}/exercise-duration?days=7
     * COMPLEX QUERY: Get exercise duration summary (without calories)
     *
     * Example response:
     * [
     *   {"exerciseName": "Push-ups", "totalDuration": 30},
     *   {"exerciseName": "Running", "totalDuration": 45}
     * ]
     */
    @GetMapping("/user/{userId}/exercise-duration")
    public ResponseEntity<?> getExerciseDuration(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "7") int days) {

        if (days < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "days must be non-negative"));
        }

        List<Object[]> results = workoutService.getExerciseDurationSummary(userId, days);

        List<Map<String, Object>> durationSummary = results.stream()
                .map(result -> {
                    Map<String, Object> entry = new HashMap<>();
                    entry.put("exerciseName", result[0]);
                    entry.put("totalDuration", result[1]);
                    entry.put("unit", "minutes");
                    return entry;
                })
                .toList();

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("days", days);
        response.put("exercises", durationSummary);

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/workouts/popular-exercises?days=30
     * COMPLEX QUERY: Get most popular exercises (by frequency) in last N days
     *
     * Example: /api/workouts/popular-exercises?days=30
     */
    @GetMapping("/popular-exercises")
    public ResponseEntity<?> getPopularExercises(
            @RequestParam(defaultValue = "30") int days) {

        if (days < 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "days must be non-negative"));
        }

        List<Object[]> results = workoutService.getMostPopularExercises(days);

        List<Map<String, Object>> popularExercises = results.stream()
                .map(result -> {
                    Map<String, Object> entry = new HashMap<>();
                    entry.put("exerciseName", result[0]);
                    entry.put("frequency", result[1]);
                    return entry;
                })
                .toList();

        Map<String, Object> response = new HashMap<>();
        response.put("days", days);
        response.put("exercises", popularExercises);

        return ResponseEntity.ok(response);
    }
}