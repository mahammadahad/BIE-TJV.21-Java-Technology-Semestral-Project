package cz.cvut.fit.tjv.fitness_tracker_app.dto;

/**
 * Data Transfer Object for Exercise
 * Used for API requests/responses
 */
public class ExerciseDTO {

    private Long id;
    private String name;
    private String description;
    private Double caloriesBurnedPerMinute;

    // Constructors
    public ExerciseDTO() {
    }

    public ExerciseDTO(Long id, String name, String description, Double caloriesBurnedPerMinute) {
        this.id = id;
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

    @Override
    public String toString() {
        return "ExerciseDTO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", caloriesBurnedPerMinute=" + caloriesBurnedPerMinute +
                '}';
    }
}