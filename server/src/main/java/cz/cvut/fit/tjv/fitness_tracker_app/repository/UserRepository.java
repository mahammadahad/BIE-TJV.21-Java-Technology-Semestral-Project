package cz.cvut.fit.tjv.fitness_tracker_app.repository;

import cz.cvut.fit.tjv.fitness_tracker_app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by email
     */
    Optional<User> findByEmail(String email);

    /**
     * Find user by username
     */
    Optional<User> findByUsername(String username);

    /**
     * Find users by goal (partial match, case-insensitive)
     */
    List<User> findByGoalContainingIgnoreCase(String goal);

    /**
     * Find users by age range
     */
    List<User> findByAgeBetween(Integer minAge, Integer maxAge);

    /**
     * Check if username exists
     */
    boolean existsByUsername(String username);

    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Find users by BMI range
     * BMI = weight / (height/100)^2
     */
    @Query("""
        SELECT u
        FROM User u
        WHERE u.weight IS NOT NULL 
        AND u.height IS NOT NULL
        AND u.height > 0
        AND (u.weight / ((u.height / 100.0) * (u.height / 100.0))) >= :minBmi
        AND (u.weight / ((u.height / 100.0) * (u.height / 100.0))) <= :maxBmi
    """)
    List<User> findUsersByBmiRange(@Param("minBmi") double minBmi, @Param("maxBmi") double maxBmi);

    /**
     * Find active users (users with at least minWorkouts workouts)
     */
    @Query("""
        SELECT u
        FROM User u
        WHERE SIZE(u.workouts) >= :minWorkouts
    """)
    List<User> findActiveUsers(@Param("minWorkouts") long minWorkouts);
}