package com.example.fitness.repository;

import com.example.fitness.model.Workout;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {

    List<Workout> findByMemberId(Long memberId);

    List<Workout> findByTypeIgnoreCase(String type);

    List<Workout> findByMemberIdAndTypeIgnoreCase(Long memberId, String type);

    long countByMemberId(Long memberId);

    void deleteByMemberId(Long memberId);

    @Query("SELECT COALESCE(SUM(w.durationMinutes), 0) FROM Workout w")
    long totalMinutes();

    @Query("SELECT COALESCE(SUM(w.caloriesBurned), 0) FROM Workout w")
    long totalCalories();

    @Query("SELECT COALESCE(SUM(w.durationMinutes), 0) FROM Workout w WHERE w.memberId = :memberId")
    long totalMinutesByMember(@Param("memberId") Long memberId);

    @Query("SELECT COALESCE(SUM(w.caloriesBurned), 0) FROM Workout w WHERE w.memberId = :memberId")
    long totalCaloriesByMember(@Param("memberId") Long memberId);
}
