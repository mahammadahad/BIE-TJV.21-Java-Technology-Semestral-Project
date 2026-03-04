package cz.cvut.fit.tjv.fitness_tracker_app.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI fitnessTrackerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("💪 Personal Fitness Tracker API")
                        .description("""
                                ## Project Description
                                
                                This is a full-stack **client-server application** for tracking personal fitness data. 
                                Users can log workouts, exercises, and follow fitness plans created by trainers or advanced users.
                                
                                ### Features
                                - Complete CRUD operations for all domain entities (Users, Workouts, Exercises, Fitness Plans)
                                - Many-to-many relationships between Workouts-Exercises and FitnessPlan-Exercises
                                - Complex JPQL queries for analytics and statistics
                                - RESTful web service architecture
                                - Built with Java Spring Boot and JPA/Hibernate ORM
                                
                                ### Domain Model
                                - **User**: Tracks personal information (username, email, age, weight, height, goal)
                                - **Workout**: Represents a workout session linked to a user
                                - **Exercise**: Catalog of exercises with calorie burn rates
                                - **FitnessPlan**: Pre-designed workout plans with different difficulty levels
                                - **WorkoutExercise**: Many-to-many relationship between Workouts and Exercises
                                - **FitnessPlanExercise**: Many-to-many relationship between Fitness Plans and Exercises
                                
                                ### Example Complex Query
                                Get all exercises performed by a user in the last 7 days, including total calories burned.
                                """)
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Mahammad Ahadzade")
                                .email("ahadzade@fit.cvut.cz")
                                .url("https://gitlab.fit.cvut.cz/<username>/fitness-tracker-server"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local Development Server"),
                        new Server()
                                .url("https://api.fitness-tracker.com")
                                .description("Production Server (if applicable)")
                ))
                .tags(List.of(
                        new Tag()
                                .name("Users")
                                .description("Operations related to user management and profile information"),
                        new Tag()
                                .name("Workouts")
                                .description("Endpoints for managing workout sessions, including CRUD operations and analytics"),
                        new Tag()
                                .name("Exercises")
                                .description("Exercise catalog management with search and filtering capabilities"),
                        new Tag()
                                .name("Fitness Plans")
                                .description("Pre-designed workout plans with various difficulty levels (Beginner, Intermediate, Advanced)"),
                        new Tag()
                                .name("Workout Exercises")
                                .description("Many-to-many relationship management between workouts and exercises"),
                        new Tag()
                                .name("Statistics & Analytics")
                                .description("Complex queries for workout statistics, leaderboards, and user progress tracking")
                ));
    }
}