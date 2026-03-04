package cz.cvut.fit.tjv.fitness_tracker_app.repository;

import cz.cvut.fit.tjv.fitness_tracker_app.dto.ExerciseSummary;
import cz.cvut.fit.tjv.fitness_tracker_app.entity.Exercise;
import cz.cvut.fit.tjv.fitness_tracker_app.entity.User;
import cz.cvut.fit.tjv.fitness_tracker_app.entity.Workout;
import cz.cvut.fit.tjv.fitness_tracker_app.entity.WorkoutExercise;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class WorkoutRepositoryComplexQueryTest {

    @Autowired
    private WorkoutRepository workoutRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExerciseRepository exerciseRepository;

    @Autowired
    private TestEntityManager entityManager;

    /**
     * Helper method to create a complete user with all required fields
     */
    private User createTestUser(String username, String email, String password, String goal) {
        User user = new User(username, email, password);
        user.setAge(25);
        user.setWeight(70);
        user.setHeight(175);
        user.setGoal(goal);
        return userRepository.save(user);
    }

    /**
     * Test the main complex JPQL query: findRecentExerciseSummary
     * This tests multiple joins, aggregation, grouping, and date filtering
     */
    @Test
    void findRecentExerciseSummary_LastSevenDays_ReturnsCorrectCalories() {
        // Arrange: Create test data
        User user = createTestUser("test_user", "test@example.com", "password123", "Build muscle");

        // Create exercises with different calorie burn rates
        Exercise pushups = new Exercise("Push-ups", "Upper body exercise", 5.0);
        pushups = exerciseRepository.save(pushups);

        Exercise squats = new Exercise("Squats", "Lower body exercise", 6.0);
        squats = exerciseRepository.save(squats);

        Exercise running = new Exercise("Running", "Cardio exercise", 10.0);
        running = exerciseRepository.save(running);

        // Workout 3 days ago (should be included)
        Workout workout1 = new Workout(user, LocalDateTime.now().minusDays(3), 60.0);
        workout1 = workoutRepository.save(workout1);

        // Push-ups: 20 minutes * 5 cal/min = 100 calories
        WorkoutExercise we1 = new WorkoutExercise(workout1, pushups, 3, 15, 20);
        workout1.getExercises().add(we1);

        // Squats: 15 minutes * 6 cal/min = 90 calories
        WorkoutExercise we2 = new WorkoutExercise(workout1, squats, 3, 20, 15);
        workout1.getExercises().add(we2);

        workoutRepository.save(workout1);

        // Workout 5 days ago (should be included)
        Workout workout2 = new Workout(user, LocalDateTime.now().minusDays(5), 30.0);
        workout2 = workoutRepository.save(workout2);

        // Push-ups: 10 minutes * 5 cal/min = 50 calories
        WorkoutExercise we3 = new WorkoutExercise(workout2, pushups, 2, 10, 10);
        workout2.getExercises().add(we3);

        // Running: 20 minutes * 10 cal/min = 200 calories
        WorkoutExercise we4 = new WorkoutExercise(workout2, running, 1, 1, 20);
        workout2.getExercises().add(we4);

        workoutRepository.save(workout2);

        // Workout 10 days ago (should NOT be included - outside 7 day range)
        Workout workout3 = new Workout(user, LocalDateTime.now().minusDays(10), 45.0);
        workout3 = workoutRepository.save(workout3);

        // Squats: 25 minutes * 6 cal/min = 150 calories (but should NOT count)
        WorkoutExercise we5 = new WorkoutExercise(workout3, squats, 5, 15, 25);
        workout3.getExercises().add(we5);

        workoutRepository.save(workout3);

        // Clear persistence context to ensure fresh data retrieval
        entityManager.flush();
        entityManager.clear();

        // Act: Execute the complex JPQL query
        LocalDateTime fromDate = LocalDateTime.now().minusDays(7);
        List<ExerciseSummary> result = workoutRepository.findRecentExerciseSummary(user.getId(), fromDate);

        // Assert: Verify results
        assertNotNull(result, "Result should not be null");
        assertEquals(3, result.size(), "Should have 3 different exercises in last 7 days");

        // Verify Push-ups total: 100 (workout1) + 50 (workout2) = 150 calories
        ExerciseSummary pushupsSummary = result.stream()
                .filter(s -> s.getExerciseName().equals("Push-ups"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Push-ups not found in results"));
        assertEquals(150.0, pushupsSummary.getTotalCaloriesBurned(), 0.01,
                "Push-ups should have 150 total calories burned");

        // Verify Running total: 200 (workout2 only)
        ExerciseSummary runningSummary = result.stream()
                .filter(s -> s.getExerciseName().equals("Running"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Running not found in results"));
        assertEquals(200.0, runningSummary.getTotalCaloriesBurned(), 0.01,
                "Running should have 200 total calories burned");

        // Verify Squats total: 90 (workout1 only, workout3 is excluded)
        ExerciseSummary squatsSummary = result.stream()
                .filter(s -> s.getExerciseName().equals("Squats"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Squats not found in results"));
        assertEquals(90.0, squatsSummary.getTotalCaloriesBurned(), 0.01,
                "Squats should have 90 total calories (workout from 10 days ago excluded)");
    }

    /**
     * Test edge case: User with no workouts
     */
    @Test
    void findRecentExerciseSummary_NoWorkouts_ReturnsEmptyList() {
        // Arrange
        User user = createTestUser("empty_user", "empty@example.com", "password123", "Lose weight");

        entityManager.flush();
        entityManager.clear();

        // Act
        LocalDateTime fromDate = LocalDateTime.now().minusDays(7);
        List<ExerciseSummary> result = workoutRepository.findRecentExerciseSummary(user.getId(), fromDate);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertTrue(result.isEmpty(), "Result should be empty when user has no workouts");
    }

    /**
     * Test edge case: User with workouts but all outside date range
     */
    @Test
    void findRecentExerciseSummary_AllWorkoutsOutsideDateRange_ReturnsEmptyList() {
        // Arrange
        User user = createTestUser("old_workouts_user", "old@example.com", "password123", "Stay fit");

        Exercise pushups = new Exercise("Push-ups", "Upper body exercise", 5.0);
        pushups = exerciseRepository.save(pushups);

        // Workout 30 days ago (outside 7 day range)
        Workout oldWorkout = new Workout(user, LocalDateTime.now().minusDays(30), 45.0);
        oldWorkout = workoutRepository.save(oldWorkout);

        WorkoutExercise we = new WorkoutExercise(oldWorkout, pushups, 3, 15, 20);
        oldWorkout.getExercises().add(we);
        workoutRepository.save(oldWorkout);

        entityManager.flush();
        entityManager.clear();

        // Act
        LocalDateTime fromDate = LocalDateTime.now().minusDays(7);
        List<ExerciseSummary> result = workoutRepository.findRecentExerciseSummary(user.getId(), fromDate);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Should return empty when all workouts are outside date range");
    }

    /**
     * Test edge case: Multiple users, query returns only target user's data
     */
    @Test
    void findRecentExerciseSummary_MultipleUsers_ReturnsOnlyTargetUserData() {
        // Arrange
        User user1 = createTestUser("user1", "user1@example.com", "password123", "Build muscle");
        User user2 = createTestUser("user2", "user2@example.com", "password456", "Lose weight");

        Exercise pushups = new Exercise("Push-ups", "Upper body exercise", 5.0);
        pushups = exerciseRepository.save(pushups);

        // User 1 workout
        Workout workout1 = new Workout(user1, LocalDateTime.now().minusDays(3), 30.0);
        workout1 = workoutRepository.save(workout1);
        WorkoutExercise we1 = new WorkoutExercise(workout1, pushups, 3, 15, 20);
        workout1.getExercises().add(we1);
        workoutRepository.save(workout1);

        // User 2 workout
        Workout workout2 = new Workout(user2, LocalDateTime.now().minusDays(3), 30.0);
        workout2 = workoutRepository.save(workout2);
        WorkoutExercise we2 = new WorkoutExercise(workout2, pushups, 3, 15, 30);
        workout2.getExercises().add(we2);
        workoutRepository.save(workout2);

        entityManager.flush();
        entityManager.clear();

        // Act
        LocalDateTime fromDate = LocalDateTime.now().minusDays(7);
        List<ExerciseSummary> result = workoutRepository.findRecentExerciseSummary(user1.getId(), fromDate);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Push-ups", result.get(0).getExerciseName());
        // User1: 20 min * 5 cal/min = 100 (not 150 from user2)
        assertEquals(100.0, result.get(0).getTotalCaloriesBurned(), 0.01,
                "Should only include user1's calories, not user2's");
    }

    /**
     * Test edge case: Same exercise performed multiple times in same workout
     */
    @Test
    void findRecentExerciseSummary_SameExerciseMultipleTimes_AggregatesCorrectly() {
        // Arrange
        User user = createTestUser("test_user", "test@example.com", "password123", "Build muscle");

        Exercise pushups = new Exercise("Push-ups", "Upper body exercise", 5.0);
        pushups = exerciseRepository.save(pushups);

        // First workout: 10 minutes
        Workout workout1 = new Workout(user, LocalDateTime.now().minusDays(2), 30.0);
        workout1 = workoutRepository.save(workout1);
        WorkoutExercise we1 = new WorkoutExercise(workout1, pushups, 3, 15, 10);
        workout1.getExercises().add(we1);
        workoutRepository.save(workout1);

        // Second workout (same day): 15 minutes
        Workout workout2 = new Workout(user, LocalDateTime.now().minusDays(2).plusHours(2), 30.0);
        workout2 = workoutRepository.save(workout2);
        WorkoutExercise we2 = new WorkoutExercise(workout2, pushups, 3, 20, 15);
        workout2.getExercises().add(we2);
        workoutRepository.save(workout2);

        entityManager.flush();
        entityManager.clear();

        // Act
        LocalDateTime fromDate = LocalDateTime.now().minusDays(7);
        List<ExerciseSummary> result = workoutRepository.findRecentExerciseSummary(user.getId(), fromDate);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size(), "Should group by exercise name");
        assertEquals("Push-ups", result.get(0).getExerciseName());
        // Total: (10 min * 5) + (15 min * 5) = 50 + 75 = 125 calories
        assertEquals(125.0, result.get(0).getTotalCaloriesBurned(), 0.01,
                "Should aggregate the same exercise across multiple workouts");
    }
    /**
     * Test edge case: Exercise with zero calories burned per minute
     */
    @Test
    void findRecentExerciseSummary_ZeroCaloriesPerMinute_ReturnsZero() {
        // Arrange
        User user = createTestUser("test_user", "test@example.com", "password123", "Flexibility");

        Exercise stretching = new Exercise("Stretching", "Flexibility exercise", 0.0);
        stretching = exerciseRepository.save(stretching);

        Workout workout = new Workout(user, LocalDateTime.now().minusDays(2), 30.0);
        workout = workoutRepository.save(workout);

        WorkoutExercise we = new WorkoutExercise(workout, stretching, 1, 10, 20);
        workout.getExercises().add(we);
        workoutRepository.save(workout);

        entityManager.flush();
        entityManager.clear();

        // Act
        LocalDateTime fromDate = LocalDateTime.now().minusDays(7);
        List<ExerciseSummary> result = workoutRepository.findRecentExerciseSummary(user.getId(), fromDate);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Stretching", result.get(0).getExerciseName());
        assertEquals(0.0, result.get(0).getTotalCaloriesBurned(), 0.01,
                "Should handle zero calories per minute correctly");
    }

    /**
     * Test that results are ordered by exercise name (as per ORDER BY in query)
     */
    @Test
    void findRecentExerciseSummary_ResultsOrderedByName() {
        // Arrange
        User user = createTestUser("test_user", "test@example.com", "password123", "General fitness");

        Exercise yoga = new Exercise("Yoga", "Flexibility", 3.0);
        yoga = exerciseRepository.save(yoga);

        Exercise running = new Exercise("Running", "Cardio", 10.0);
        running = exerciseRepository.save(running);

        Exercise cycling = new Exercise("Cycling", "Cardio", 8.0);
        cycling = exerciseRepository.save(cycling);

        Workout workout = new Workout(user, LocalDateTime.now().minusDays(2), 90.0);
        workout = workoutRepository.save(workout);

        workout.getExercises().add(new WorkoutExercise(workout, yoga, null, null, 20));
        workout.getExercises().add(new WorkoutExercise(workout, running, null, null, 30));
        workout.getExercises().add(new WorkoutExercise(workout, cycling, null, null, 40));

        workoutRepository.save(workout);

        entityManager.flush();
        entityManager.clear();

        // Act
        LocalDateTime fromDate = LocalDateTime.now().minusDays(7);
        List<ExerciseSummary> result = workoutRepository.findRecentExerciseSummary(user.getId(), fromDate);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        // Should be ordered alphabetically: Cycling, Running, Yoga
        assertEquals("Cycling", result.get(0).getExerciseName());
        assertEquals("Running", result.get(1).getExerciseName());
        assertEquals("Yoga", result.get(2).getExerciseName());
    }
}