package cz.cvut.fit.tjv.fitness_tracker_app.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "fitness_plan_exercise")
public class FitnessPlanExercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fitness_plan_id", nullable = false)
    private FitnessPlan fitnessPlan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;

    @Column(name = "sets")
    private Integer sets;

    @Column(name = "reps")
    private Integer reps;

    // Constructors
    public FitnessPlanExercise() {
    }

    public FitnessPlanExercise(FitnessPlan fitnessPlan, Exercise exercise, Integer sets, Integer reps) {
        this.fitnessPlan = fitnessPlan;
        this.exercise = exercise;
        this.sets = sets;
        this.reps = reps;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public FitnessPlan getFitnessPlan() {
        return fitnessPlan;
    }

    public void setFitnessPlan(FitnessPlan fitnessPlan) {
        this.fitnessPlan = fitnessPlan;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FitnessPlanExercise that = (FitnessPlanExercise) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "FitnessPlanExercise{" +
                "id=" + id +
                ", sets=" + sets +
                ", reps=" + reps +
                '}';
    }
}