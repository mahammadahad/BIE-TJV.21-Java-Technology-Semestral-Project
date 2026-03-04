package cz.cvut.fit.tjv.fitness_tracker_app.dto;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for Workout
 * Used for API requests/responses
 */
public class WorkoutDTO {

    private Long id;
    private Long userId;
    private LocalDateTime date;
    private Double duration;
    private String notes;

    // Constructors
    public WorkoutDTO() {
    }

    public WorkoutDTO(Long id, Long userId, LocalDateTime date, Double duration, String notes) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.duration = duration;
        this.notes = notes;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public Double getDuration() {
        return duration;
    }

    public void setDuration(Double duration) {
        this.duration = duration;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return "WorkoutDTO{" +
                "id=" + id +
                ", userId=" + userId +
                ", date=" + date +
                ", duration=" + duration +
                ", notes='" + notes + '\'' +
                '}';
    }
}