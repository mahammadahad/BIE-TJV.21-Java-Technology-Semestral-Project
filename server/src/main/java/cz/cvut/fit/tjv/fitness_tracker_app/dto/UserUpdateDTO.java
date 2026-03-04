package cz.cvut.fit.tjv.fitness_tracker_app.dto;

/**
 * Data Transfer Object for User Profile Updates
 * Used when updating user information
 * All fields are optional (nullable) to allow partial updates
 */
public class UserUpdateDTO {

    private String username;
    private String email;
    private Integer age;
    private Integer weight;
    private Integer height;
    private String goal;

    // Constructors
    public UserUpdateDTO() {
    }

    public UserUpdateDTO(String username, String email, Integer age, Integer weight, Integer height, String goal) {
        this.username = username;
        this.email = email;
        this.age = age;
        this.weight = weight;
        this.height = height;
        this.goal = goal;
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Integer getWeight() {
        return weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    public Integer getHeight() {
        return height;
    }

    public void setHeight(Integer height) {
        this.height = height;
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    @Override
    public String toString() {
        return "UserUpdateDTO{" +
                "username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", age=" + age +
                ", weight=" + weight +
                ", height=" + height +
                ", goal='" + goal + '\'' +
                '}';
    }
}