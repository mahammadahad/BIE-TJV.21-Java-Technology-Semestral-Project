package cz.cvut.fit.tjv.fitness_tracker_app.controller;

import cz.cvut.fit.tjv.fitness_tracker_app.dto.ExerciseSummary;
import cz.cvut.fit.tjv.fitness_tracker_app.repository.WorkoutRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/exercise-summary")
@CrossOrigin(origins = "*")
public class ExerciseSummaryController {

    @Autowired
    private WorkoutRepository workoutRepository;

    /**
     * Get exercise summary for the last 7 days
     * GET /api/users/{userId}/exercise-summary
     */
    @GetMapping
    public ResponseEntity<List<ExerciseSummary>> getRecentExerciseSummary(
            @PathVariable Long userId) {
        LocalDateTime fromDate = LocalDateTime.now().minusDays(7);
        List<ExerciseSummary> summary = workoutRepository.findRecentExerciseSummary(userId, fromDate);
        return ResponseEntity.ok(summary);
    }

    /**
     * Get exercise summary for a custom date range
     * GET /api/users/{userId}/exercise-summary/custom?fromDate=2024-01-01T00:00:00
     */
    @GetMapping("/custom")
    public ResponseEntity<List<ExerciseSummary>> getExerciseSummaryFromDate(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate) {
        List<ExerciseSummary> summary = workoutRepository.findRecentExerciseSummary(userId, fromDate);
        return ResponseEntity.ok(summary);
    }
}