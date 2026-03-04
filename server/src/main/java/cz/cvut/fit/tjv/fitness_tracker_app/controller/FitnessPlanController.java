package cz.cvut.fit.tjv.fitness_tracker_app.controller;

import cz.cvut.fit.tjv.fitness_tracker_app.dto.ExerciseDTO;
import cz.cvut.fit.tjv.fitness_tracker_app.dto.FitnessPlanDTO;
import cz.cvut.fit.tjv.fitness_tracker_app.entity.FitnessPlan;
import cz.cvut.fit.tjv.fitness_tracker_app.service.FitnessPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/fitness-plans")
public class FitnessPlanController {

    private final FitnessPlanService fitnessPlanService;

    @Autowired
    public FitnessPlanController(FitnessPlanService fitnessPlanService) {
        this.fitnessPlanService = fitnessPlanService;
    }

    // Helper method to convert Entity to DTO
    private FitnessPlanDTO convertToDTO(FitnessPlan fitnessPlan) {
        FitnessPlanDTO dto = new FitnessPlanDTO();
        dto.setId(fitnessPlan.getId());
        dto.setTitle(fitnessPlan.getTitle());
        dto.setDescription(fitnessPlan.getDescription());
        dto.setLevel(fitnessPlan.getLevel());

        // Convert exercises if loaded
        if (fitnessPlan.getFitnessPlanExercises() != null && !fitnessPlan.getFitnessPlanExercises().isEmpty()) {
            List<ExerciseDTO> exerciseDTOs = fitnessPlan.getFitnessPlanExercises().stream()
                    .map(fpe -> new ExerciseDTO(
                            fpe.getExercise().getId(),
                            fpe.getExercise().getName(),
                            fpe.getExercise().getDescription(),
                            fpe.getExercise().getCaloriesBurnedPerMinute()
                    ))
                    .collect(Collectors.toList());
            dto.setExercises(exerciseDTOs);
        }

        return dto;
    }

    // Helper method to convert DTO to Entity
    private FitnessPlan convertToEntity(FitnessPlanDTO dto) {
        FitnessPlan fitnessPlan = new FitnessPlan();
        fitnessPlan.setId(dto.getId());
        fitnessPlan.setTitle(dto.getTitle());
        fitnessPlan.setDescription(dto.getDescription());
        fitnessPlan.setLevel(dto.getLevel());
        return fitnessPlan;
    }

    /**
     * Create a new fitness plan
     * POST /api/fitness-plans
     */
    @PostMapping
    public ResponseEntity<?> createFitnessPlan(@RequestBody FitnessPlanDTO fitnessPlanDTO) {
        try {
            FitnessPlan fitnessPlan = convertToEntity(fitnessPlanDTO);
            FitnessPlan created = fitnessPlanService.createFitnessPlan(fitnessPlan);
            return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(created));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred while creating fitness plan: " + e.getMessage()));
        }
    }

    /**
     * Get all fitness plans
     * GET /api/fitness-plans
     */
    @GetMapping
    public ResponseEntity<List<FitnessPlanDTO>> getAllFitnessPlans(
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "false") boolean withExercises) {

        List<FitnessPlan> plans;

        // Apply filters first, then decide whether to load exercises
        if (level != null && search != null) {
            plans = fitnessPlanService.searchFitnessPlansByLevelAndTitle(level, search);
        } else if (level != null) {
            plans = fitnessPlanService.getFitnessPlansByLevel(level);
        } else if (search != null) {
            plans = fitnessPlanService.searchFitnessPlansByTitle(search);
        } else if (withExercises) {
            plans = fitnessPlanService.getAllFitnessPlansWithExercises();
        } else {
            plans = fitnessPlanService.getAllFitnessPlans();
        }

        List<FitnessPlanDTO> dtos = plans.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    /**
     * Get fitness plan by ID
     * GET /api/fitness-plans/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getFitnessPlanById(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "false") boolean withExercises) {

        try {
            FitnessPlan plan;
            if (withExercises) {
                plan = fitnessPlanService.getFitnessPlanByIdWithExercises(id)
                        .orElseThrow(() -> new IllegalArgumentException("Fitness plan not found with id: " + id));
            } else {
                plan = fitnessPlanService.getFitnessPlanById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Fitness plan not found with id: " + id));
            }
            return ResponseEntity.ok(convertToDTO(plan));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get fitness plans by exercise
     * GET /api/fitness-plans/by-exercise/{exerciseId}
     */
    @GetMapping("/by-exercise/{exerciseId}")
    public ResponseEntity<List<FitnessPlanDTO>> getFitnessPlansByExercise(@PathVariable Long exerciseId) {
        List<FitnessPlan> plans = fitnessPlanService.getFitnessPlansByExerciseId(exerciseId);
        List<FitnessPlanDTO> dtos = plans.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * Get fitness plans with minimum exercise count
     * GET /api/fitness-plans/min-exercises/{count}
     */
    @GetMapping("/min-exercises/{count}")
    public ResponseEntity<List<FitnessPlanDTO>> getFitnessPlansByMinExercises(@PathVariable int count) {
        List<FitnessPlan> plans = fitnessPlanService.getFitnessPlansByMinExerciseCount(count);
        List<FitnessPlanDTO> dtos = plans.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * Update fitness plan (full update)
     * PUT /api/fitness-plans/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFitnessPlan(@PathVariable Long id, @RequestBody FitnessPlanDTO fitnessPlanDTO) {
        try {
            FitnessPlan fitnessPlan = convertToEntity(fitnessPlanDTO);
            FitnessPlan updated = fitnessPlanService.updateFitnessPlan(id, fitnessPlan);
            return ResponseEntity.ok(convertToDTO(updated));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred while updating fitness plan: " + e.getMessage()));
        }
    }

    /**
     * Partially update fitness plan
     * PATCH /api/fitness-plans/{id}
     */
    @PatchMapping("/{id}")
    public ResponseEntity<?> partialUpdateFitnessPlan(@PathVariable Long id, @RequestBody FitnessPlanDTO fitnessPlanDTO) {
        try {
            FitnessPlan fitnessPlan = convertToEntity(fitnessPlanDTO);
            FitnessPlan updated = fitnessPlanService.partialUpdateFitnessPlan(id, fitnessPlan);
            return ResponseEntity.ok(convertToDTO(updated));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred while updating fitness plan: " + e.getMessage()));
        }
    }

    /**
     * Delete fitness plan
     * DELETE /api/fitness-plans/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFitnessPlan(@PathVariable Long id) {
        try {
            fitnessPlanService.deleteFitnessPlan(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred while deleting fitness plan: " + e.getMessage()));
        }
    }

    /**
     * Add exercise to fitness plan
     * POST /api/fitness-plans/{planId}/exercises/{exerciseId}
     */
    @PostMapping("/{planId}/exercises/{exerciseId}")
    public ResponseEntity<?> addExerciseToFitnessPlan(
            @PathVariable Long planId,
            @PathVariable Long exerciseId,
            @RequestBody(required = false) Map<String, Integer> body) {

        try {
            Integer sets = body != null ? body.get("sets") : null;
            Integer reps = body != null ? body.get("reps") : null;

            FitnessPlan updated = fitnessPlanService.addExerciseToFitnessPlan(planId, exerciseId, sets, reps);
            return ResponseEntity.ok(convertToDTO(updated));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred: " + e.getMessage()));
        }
    }

    /**
     * Remove exercise from fitness plan
     * DELETE /api/fitness-plans/{planId}/exercises/{exerciseId}
     */
    @DeleteMapping("/{planId}/exercises/{exerciseId}")
    public ResponseEntity<?> removeExerciseFromFitnessPlan(
            @PathVariable Long planId,
            @PathVariable Long exerciseId) {

        try {
            FitnessPlan updated = fitnessPlanService.removeExerciseFromFitnessPlan(planId, exerciseId);
            return ResponseEntity.ok(convertToDTO(updated));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred: " + e.getMessage()));
        }
    }

    /**
     * Get exercise count in a fitness plan
     * GET /api/fitness-plans/{id}/exercise-count
     */
    @GetMapping("/{id}/exercise-count")
    public ResponseEntity<?> getExerciseCount(@PathVariable Long id) {
        try {
            Long count = fitnessPlanService.getExerciseCountInPlan(id);
            return ResponseEntity.ok(Map.of("count", count));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Fitness plan not found"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred: " + e.getMessage()));
        }
    }
}