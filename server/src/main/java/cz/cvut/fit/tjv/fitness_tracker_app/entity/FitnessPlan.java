package cz.cvut.fit.tjv.fitness_tracker_app.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "fitness_plan")
public class FitnessPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "level")
    private String level; // e.g., "Beginner", "Intermediate", "Advanced"

    @OneToMany(mappedBy = "fitnessPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FitnessPlanExercise> fitnessPlanExercises = new ArrayList<>();

    // Constructors
    public FitnessPlan() {
    }

    public FitnessPlan(String title, String description, String level) {
        this.title = title;
        this.description = description;
        this.level = level;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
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
        fitnessPlanExercise.setFitnessPlan(this);
    }

    public void removeFitnessPlanExercise(FitnessPlanExercise fitnessPlanExercise) {
        fitnessPlanExercises.remove(fitnessPlanExercise);
        fitnessPlanExercise.setFitnessPlan(null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FitnessPlan that = (FitnessPlan) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "FitnessPlan{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", level='" + level + '\'' +
                '}';
    }
}