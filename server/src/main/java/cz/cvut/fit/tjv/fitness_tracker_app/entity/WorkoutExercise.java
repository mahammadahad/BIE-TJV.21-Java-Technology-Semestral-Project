package cz.cvut.fit.tjv.fitness_tracker_app.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "workout_exercise")
public class WorkoutExercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workout_id", nullable = false)
    @JsonIgnoreProperties({"exercises", "user", "hibernateLazyInitializer", "handler"})
    private Workout workout;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exercise_id", nullable = false)
    @JsonIgnoreProperties({"workoutExercises", "fitnessPlanExercises", "hibernateLazyInitializer", "handler"})
    private Exercise exercise;

    @Column(name = "sets")
    private Integer sets;

    @Column(name = "reps")
    private Integer reps;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    // Constructors
    public WorkoutExercise() {
    }

    public WorkoutExercise(Workout workout, Exercise exercise) {
        this.workout = workout;
        this.exercise = exercise;
    }

    public WorkoutExercise(Workout workout, Exercise exercise, Integer durationMinutes) {
        this.workout = workout;
        this.exercise = exercise;
        this.durationMinutes = durationMinutes;
    }

    public WorkoutExercise(Workout workout, Exercise exercise, Integer sets, Integer reps, Integer durationMinutes) {
        this.workout = workout;
        this.exercise = exercise;
        this.sets = sets;
        this.reps = reps;
        this.durationMinutes = durationMinutes;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Workout getWorkout() {
        return workout;
    }

    public void setWorkout(Workout workout) {
        this.workout = workout;
    }

    public Exercise getExercise() {
        return exercise;
    }

    public void setExercise(Exercise exercise) {
        this.exercise = exercise;
    }

    public Integer getSets() {
        return sets;
    }

    public void setSets(Integer sets) {
        this.sets = sets;
    }

    public Integer getReps() {
        return reps;
    }

    public void setReps(Integer reps) {
        this.reps = reps;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    // Helper method to calculate calories burned for this specific exercise
    public Double calculateCaloriesBurned() {
        if (durationMinutes != null && exercise != null && exercise.getCaloriesBurnedPerMinute() != null) {
            return durationMinutes * exercise.getCaloriesBurnedPerMinute();
        }
        return 0.0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkoutExercise that = (WorkoutExercise) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "WorkoutExercise{" +
                "id=" + id +
                ", workoutId=" + (workout != null ? workout.getId() : null) +
                ", exerciseId=" + (exercise != null ? exercise.getId() : null) +
                ", exerciseName=" + (exercise != null ? exercise.getName() : null) +
                ", sets=" + sets +
                ", reps=" + reps +
                ", durationMinutes=" + durationMinutes +
                '}';
    }
}