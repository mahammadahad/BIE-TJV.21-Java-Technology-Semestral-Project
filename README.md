# 💪 Personal Fitness Tracker

**Semester Project – BIE-TJV.21 (Java & Spring Framework)**  
**Author: Mahammad Ahadzade**  
**GitLab Repository:** `https://gitlab.fit.cvut.cz/<username>/fitness-tracker-server`  

---

## 📌 Project Description

This project is a full-stack **client-server application** for tracking personal fitness data. Users can log workouts, exercises, and follow fitness plans created by trainers or advanced users.

The system includes:
- Java Spring Boot backend (REST API)
- Relational database with JPA/Hibernate ORM
- Client app (console, web, or desktop) that performs complex multi-step operations
- Complete CRUD for all domain entities
- Many-to-many relationships
- RESTful web service architecture

---

## 🧩 Domain Model

### 🧑 User
- `id` (Long)
- `username` (String)
- `email` (String)
- `age` (int)
- `weight`, `height`, `goal` (e.g., lose weight, gain muscle)

### 🏋️ Workout
- `id`
- `user` (many-to-one)
- `date`
- `duration`
- `notes`

### 🏃 Exercise
- `id`
- `name`
- `description`
- `caloriesBurnedPerMinute`

### 📋 FitnessPlan
- `id`
- `title`
- `description`
- `level` (Beginner, Intermediate, Advanced)

### 🔁 Relationships
- A **User** has many **Workouts**
- A **Workout** includes many **Exercises** (many-to-many via `WorkoutExercise`)
- A **FitnessPlan** includes many **Exercises** (many-to-many)

---

## 🔍 Complex Query (JPQL)

> Get all exercises performed by a user in the last 7 days, including total calories burned.

**JPQL Example:**
```java
@Query("""
    SELECT new com.example.dto.ExerciseSummary(e.name, SUM(we.duration * e.caloriesBurnedPerMinute))
    FROM Workout w
    JOIN w.exercises we
    JOIN we.exercise e
    WHERE w.user.id = :userId AND w.date >= :fromDate
    GROUP BY e.name
""")
List<ExerciseSummary> findRecentExerciseSummary(@Param("userId") Long userId, @Param("fromDate") LocalDate fromDate);
