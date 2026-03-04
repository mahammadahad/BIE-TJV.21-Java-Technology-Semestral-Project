package cz.cvut.fit.tjv.fitness_tracker_app.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "workout")
public class Workout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"workouts", "hibernateLazyInitializer", "handler"})
    private User user;

    @Column(name = "date", nullable = false)
    private LocalDateTime date;

    @Column(name = "duration")
    private Double duration;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @OneToMany(mappedBy = "workout", cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.List<WorkoutExercise> exercises = new java.util.ArrayList<>();

    public java.util.List<WorkoutExercise> getExercises() {
        return exercises;
    }

    public void setExercises(java.util.List<WorkoutExercise> exercises) {
        this.exercises = exercises;
    }

    // Constructors
    public Workout() {
    }

    public Workout(User user, LocalDateTime date, Double duration) {
        this.user = user;
        this.date = date;
        this.duration = duration;
    }

    public Workout(User user, LocalDateTime date, Double duration, String notes) {
        this.user = user;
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Workout workout = (Workout) o;
        return Objects.equals(id, workout.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Workout{" +
                "id=" + id +
                ", userId=" + (user != null ? user.getId() : null) +
                ", date=" + date +
                ", duration=" + duration +
                ", notes='" + notes + '\'' +
                '}';
    }
}