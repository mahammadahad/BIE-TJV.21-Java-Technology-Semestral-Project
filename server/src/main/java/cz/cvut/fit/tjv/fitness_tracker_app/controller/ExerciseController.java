package cz.cvut.fit.tjv.fitness_tracker_app.controller;

import cz.cvut.fit.tjv.fitness_tracker_app.dto.ExerciseDTO;
import cz.cvut.fit.tjv.fitness_tracker_app.entity.Exercise;
import cz.cvut.fit.tjv.fitness_tracker_app.service.ExerciseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/exercises")
public class ExerciseController {

    @Autowired
    private ExerciseService exerciseService;

    // Helper method to convert Entity to DTO
    private ExerciseDTO convertToDTO(Exercise exercise) {
        return new ExerciseDTO(
                exercise.getId(),
                exercise.getName(),
                exercise.getDescription(),
                exercise.getCaloriesBurnedPerMinute()
        );
    }

    // Helper method to convert DTO to Entity
    private Exercise convertToEntity(ExerciseDTO dto) {
        Exercise exercise = new Exercise();
        exercise.setId(dto.getId());
        exercise.setName(dto.getName());
        exercise.setDescription(dto.getDescription());
        exercise.setCaloriesBurnedPerMinute(dto.getCaloriesBurnedPerMinute());
        return exercise;
    }

    /**
     * GET /api/exercises - Get all exercises
     */
    @GetMapping
    public ResponseEntity<List<ExerciseDTO>> getAllExercises() {
        List<Exercise> exercises = exerciseService.getAllExercises();
        List<ExerciseDTO> dtos = exercises.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * GET /api/exercises/{id} - Get exercise by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getExerciseById(@PathVariable Long id) {
        try {
            Optional<Exercise> exercise = exerciseService.getExerciseById(id);
            if (exercise.isPresent()) {
                return ResponseEntity.ok(convertToDTO(exercise.get()));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Exercise not found with id: " + id));
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/exercises/name/{name} - Get exercise by name
     */
    @GetMapping("/name/{name}")
    public ResponseEntity<?> getExerciseByName(@PathVariable String name) {
        try {
            Optional<Exercise> exercise = exerciseService.getExerciseByName(name);
            if (exercise.isPresent()) {
                return ResponseEntity.ok(convertToDTO(exercise.get()));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Exercise not found with name: " + name));
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * POST /api/exercises - Create a new exercise
     */
    @PostMapping
    public ResponseEntity<?> createExercise(@RequestBody ExerciseDTO exerciseDTO) {
        try {
            Exercise exercise = convertToEntity(exerciseDTO);
            Exercise createdExercise = exerciseService.createExercise(exercise);
            return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(createdExercise));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred while creating exercise: " + e.getMessage()));
        }
    }

    /**
     * PUT /api/exercises/{id} - Update an existing exercise
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateExercise(
            @PathVariable Long id,
            @RequestBody ExerciseDTO exerciseDTO) {
        try {
            Exercise exercise = convertToEntity(exerciseDTO);
            Exercise updatedExercise = exerciseService.updateExercise(id, exercise);
            return ResponseEntity.ok(convertToDTO(updatedExercise));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred while updating exercise: " + e.getMessage()));
        }
    }

    /**
     * PATCH /api/exercises/{id} - Partially update an exercise
     * Note: This uses the same updateExercise method since it already handles partial updates
     */
    @PatchMapping("/{id}")
    public ResponseEntity<?> partialUpdateExercise(
            @PathVariable Long id,
            @RequestBody ExerciseDTO exerciseDTO) {
        try {
            Exercise exercise = convertToEntity(exerciseDTO);
            Exercise updatedExercise = exerciseService.updateExercise(id, exercise);
            return ResponseEntity.ok(convertToDTO(updatedExercise));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred while updating exercise: " + e.getMessage()));
        }
    }

    /**
     * DELETE /api/exercises/{id} - Delete an exercise
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteExercise(@PathVariable Long id) {
        try {
            exerciseService.deleteExercise(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred while deleting exercise: " + e.getMessage()));
        }
    }

    /**
     * GET /api/exercises/search/by-name?keyword=running
     * Search exercises by name
     */
    @GetMapping("/search/by-name")
    public ResponseEntity<List<ExerciseDTO>> searchByName(@RequestParam String keyword) {
        List<Exercise> exercises = exerciseService.searchExercisesByName(keyword);
        List<ExerciseDTO> dtos = exercises.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * GET /api/exercises/search/by-description?keyword=cardio
     * Search exercises by description
     */
    @GetMapping("/search/by-description")
    public ResponseEntity<List<ExerciseDTO>> searchByDescription(@RequestParam String keyword) {
        List<Exercise> exercises = exerciseService.searchExercisesByDescription(keyword);
        List<ExerciseDTO> dtos = exercises.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * GET /api/exercises/search/by-min-calories?minCalories=5.0
     * Get exercises with minimum calories burned per minute
     */
    @GetMapping("/search/by-min-calories")
    public ResponseEntity<?> getExercisesByMinCalories(@RequestParam Double minCalories) {
        try {
            if (minCalories < 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "minCalories must be non-negative"));
            }

            List<Exercise> exercises = exerciseService.findExercisesByMinimumCalories(minCalories);
            List<ExerciseDTO> dtos = exercises.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred: " + e.getMessage()));
        }
    }

    /**
     * GET /api/exercises/search/by-calorie-range?minCalories=5.0&maxCalories=15.0
     * Get exercises within calorie range
     */
    @GetMapping("/search/by-calorie-range")
    public ResponseEntity<?> getExercisesByCalorieRange(
            @RequestParam Double minCalories,
            @RequestParam Double maxCalories) {
        try {
            if (minCalories < 0 || maxCalories < 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "Calorie values must be non-negative"));
            }
            if (minCalories > maxCalories) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "minCalories cannot be greater than maxCalories"));
            }

            List<Exercise> exercises = exerciseService.findExercisesByCalorieRange(minCalories, maxCalories);
            List<ExerciseDTO> dtos = exercises.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred: " + e.getMessage()));
        }
    }

    /**
     * GET /api/exercises/in-fitness-plans
     * Get exercises that are part of fitness plans
     */
    @GetMapping("/in-fitness-plans")
    public ResponseEntity<List<ExerciseDTO>> getExercisesInFitnessPlans() {
        List<Exercise> exercises = exerciseService.getExercisesInFitnessPlans();
        List<ExerciseDTO> dtos = exercises.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * GET /api/exercises/count
     * Get total count of exercises
     */
    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getExerciseCount() {
        long count = exerciseService.countExercises();
        return ResponseEntity.ok(Map.of("count", count));
    }

    /**
     * GET /api/exercises/exists/{id}
     * Check if exercise exists by ID
     */
    @GetMapping("/exists/{id}")
    public ResponseEntity<Map<String, Boolean>> exerciseExists(@PathVariable Long id) {
        boolean exists = exerciseService.existsById(id);
        return ResponseEntity.ok(Map.of("exists", exists));
    }

    /**
     * GET /api/exercises/exists/name/{name}
     * Check if exercise exists by name
     */
    @GetMapping("/exists/name/{name}")
    public ResponseEntity<Map<String, Boolean>> exerciseExistsByName(@PathVariable String name) {
        boolean exists = exerciseService.existsByName(name);
        return ResponseEntity.ok(Map.of("exists", exists));
    }
}