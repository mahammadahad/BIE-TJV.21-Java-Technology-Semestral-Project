package cz.cvut.fit.tjv.fitness_tracker_app.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "exercise")
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "calories_burned_per_minute")
    private Double caloriesBurnedPerMinute;

    @OneToMany(mappedBy = "exercise", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FitnessPlanExercise> fitnessPlanExercises = new ArrayList<>();

    // Constructors
    public Exercise() {}

    public Exercise(String name, String description, Double caloriesBurnedPerMinute) {
        this.name = name;
        this.description = description;
        this.caloriesBurnedPerMinute = caloriesBurnedPerMinute;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getCaloriesBurnedPerMinute() {
        return caloriesBurnedPerMinute;
    }

    public void setCaloriesBurnedPerMinute(Double caloriesBurnedPerMinute) {
        this.caloriesBurnedPerMinute = caloriesBurnedPerMinute;
    }

    public List<FitnessPlanExercise> getFitnessPlanExercises() {
        return fitnessPlanExercises;
    }

    public void setFitnessPlanExercises(List<FitnessPlanExercise> fitnessPlanExercises) {
        this.fitnessPlanExercises = fitnessPlanExercises;
    }

    // Helper methods for bidirectional relationships
    public void addFitnessPlanExercise(FitnessPlanExercise fitnessPlanExercise) {
        fitnessPlanExercises.add(fitnessPlanExercise);
        fitnessPlanExercise.setExercise(this);
    }

    public void removeFitnessPlanExercise(FitnessPlanExercise fitnessPlanExercise) {
        fitnessPlanExercises.remove(fitnessPlanExercise);
        fitnessPlanExercise.setExercise(null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Exercise exercise = (Exercise) o;
        return Objects.equals(id, exercise.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Exercise{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", caloriesBurnedPerMinute=" + caloriesBurnedPerMinute +
                '}';
    }
}
