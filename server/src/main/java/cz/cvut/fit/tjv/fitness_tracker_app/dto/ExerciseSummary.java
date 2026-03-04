package cz.cvut.fit.tjv.fitness_tracker_app.dto;

public class ExerciseSummary {
    private String exerciseName;
    private Double totalCaloriesBurned;

    // Constructor matching JPQL SELECT new clause
    public ExerciseSummary(String exerciseName, Double totalCaloriesBurned) {
        this.exerciseName = exerciseName;
        this.totalCaloriesBurned = totalCaloriesBurned;
    }

    // Getters and setters
    public String getExerciseName() {
        return exerciseName;
    }

    public void setExerciseName(String exerciseName) {
        this.exerciseName = exerciseName;
    }

    public Double getTotalCaloriesBurned() {
        return totalCaloriesBurned;
    }

    public void setTotalCaloriesBurned(Double totalCaloriesBurned) {
        this.totalCaloriesBurned = totalCaloriesBurned;
    }

    @Override
    public String toString() {
        return "ExerciseSummary{" +
                "exerciseName='" + exerciseName + '\'' +
                ", totalCaloriesBurned=" + totalCaloriesBurned +
                '}';
    }
}