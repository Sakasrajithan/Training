package com.example.fitness.repository;

import com.example.fitness.model.Workout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {

    List<Workout> findByTypeIgnoreCase(String type);

    @Query("SELECT COALESCE(SUM(w.durationMinutes), 0) FROM Workout w")
    long totalMinutes();

    @Query("SELECT COALESCE(SUM(w.caloriesBurned), 0) FROM Workout w")
    long totalCalories();
}
