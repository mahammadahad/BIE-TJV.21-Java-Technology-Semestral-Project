package cz.cvut.fit.tjv.fitness_tracker_app.service;

import cz.cvut.fit.tjv.fitness_tracker_app.entity.User;
import cz.cvut.fit.tjv.fitness_tracker_app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Create a new user
     */
    public User createUser(User user) {
        if (user.getId() != null) {
            throw new IllegalArgumentException("New user should not have an ID");
        }
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username '" + user.getUsername() + "' already exists");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email '" + user.getEmail() + "' already exists");
        }
        return userRepository.save(user);
    }

    /**
     * Get all users
     */
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Get user by ID
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Get user by email
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Get user by username
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Get users by goal
     */
    @Transactional(readOnly = true)
    public List<User> getUsersByGoal(String goal) {
        return userRepository.findByGoalContainingIgnoreCase(goal);
    }

    /**
     * Update an existing user
     */
    public User updateUser(Long id, User updatedUser) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        // Check if username is being changed to an existing username
        if (!existingUser.getUsername().equals(updatedUser.getUsername())
                && userRepository.existsByUsername(updatedUser.getUsername())) {
            throw new IllegalArgumentException("Username '" + updatedUser.getUsername() + "' already exists");
        }

        // Check if email is being changed to an existing email
        if (!existingUser.getEmail().equals(updatedUser.getEmail())
                && userRepository.existsByEmail(updatedUser.getEmail())) {
            throw new IllegalArgumentException("Email '" + updatedUser.getEmail() + "' already exists");
        }

        existingUser.setUsername(updatedUser.getUsername());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setPassword(updatedUser.getPassword());
        existingUser.setAge(updatedUser.getAge());
        existingUser.setWeight(updatedUser.getWeight());
        existingUser.setHeight(updatedUser.getHeight());
        existingUser.setGoal(updatedUser.getGoal());

        return userRepository.save(existingUser);
    }

    /**
     * Partially update a user (only non-null fields)
     */
    public User partialUpdateUser(Long id, User partialUser) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        if (partialUser.getUsername() != null) {
            if (!existingUser.getUsername().equals(partialUser.getUsername())
                    && userRepository.existsByUsername(partialUser.getUsername())) {
                throw new IllegalArgumentException("Username '" + partialUser.getUsername() + "' already exists");
            }
            existingUser.setUsername(partialUser.getUsername());
        }
        if (partialUser.getEmail() != null) {
            if (!existingUser.getEmail().equals(partialUser.getEmail())
                    && userRepository.existsByEmail(partialUser.getEmail())) {
                throw new IllegalArgumentException("Email '" + partialUser.getEmail() + "' already exists");
            }
            existingUser.setEmail(partialUser.getEmail());
        }
        if (partialUser.getPassword() != null) {
            existingUser.setPassword(partialUser.getPassword());
        }
        if (partialUser.getAge() != null) {
            existingUser.setAge(partialUser.getAge());
        }
        if (partialUser.getWeight() != null) {
            existingUser.setWeight(partialUser.getWeight());
        }
        if (partialUser.getHeight() != null) {
            existingUser.setHeight(partialUser.getHeight());
        }
        if (partialUser.getGoal() != null) {
            existingUser.setGoal(partialUser.getGoal());
        }

        return userRepository.save(existingUser);
    }

    /**
     * Delete a user by ID
     */
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    /**
     * Get users by BMI range
     */
    @Transactional(readOnly = true)
    public List<User> getUsersByBmiRange(double minBmi, double maxBmi) {
        return userRepository.findUsersByBmiRange(minBmi, maxBmi);
    }

    /**
     * Get active users (users with minimum workout count)
     */
    @Transactional(readOnly = true)
    public List<User> getActiveUsers(long minWorkouts) {
        return userRepository.findActiveUsers(minWorkouts);
    }

    /**
     * Get users by age range
     */
    @Transactional(readOnly = true)
    public List<User> getUsersByAgeRange(Integer minAge, Integer maxAge) {
        return userRepository.findByAgeBetween(minAge, maxAge);
    }

    /**
     * Check if user exists
     */
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        return userRepository.existsById(id);
    }
}