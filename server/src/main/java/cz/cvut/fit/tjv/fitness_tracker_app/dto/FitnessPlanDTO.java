package cz.cvut.fit.tjv.fitness_tracker_app.dto;

import java.util.List;

public class FitnessPlanDTO {

    private Long id;
    private String title;
    private String description;
    private String level;
    private List<ExerciseDTO> exercises;

    // Constructors
    public FitnessPlanDTO() {
    }

    public FitnessPlanDTO(Long id, String title, String description, String level) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.level = level;
    }

    public FitnessPlanDTO(Long id, String title, String description, String level, List<ExerciseDTO> exercises) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.level = level;
        this.exercises = exercises;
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

    public List<ExerciseDTO> getExercises() {
        return exercises;
    }

    public void setExercises(List<ExerciseDTO> exercises) {
        this.exercises = exercises;
    }
}