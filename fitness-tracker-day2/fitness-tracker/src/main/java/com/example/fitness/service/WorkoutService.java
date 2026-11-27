package com.example.fitness.service;

import com.example.fitness.exception.ResourceNotFoundException;
import com.example.fitness.model.Workout;
import com.example.fitness.repository.WorkoutRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class WorkoutService {

    private final WorkoutRepository repository;

    public WorkoutService(WorkoutRepository repository) {
        this.repository = repository;
    }

    public List<Workout> getAll(String type) {
        if (type != null && !type.isBlank()) {
            return repository.findByTypeIgnoreCase(type);
        }
        return repository.findAll();
    }

    public Workout getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workout not found with id " + id));
    }

    public Workout create(Workout workout) {
        workout.setId(null);
        return repository.save(workout);
    }

    public Workout update(Long id, Workout updated) {
        Workout existing = getById(id);
        existing.setName(updated.getName());
        existing.setType(updated.getType());
        existing.setDurationMinutes(updated.getDurationMinutes());
        existing.setCaloriesBurned(updated.getCaloriesBurned());
        existing.setWorkoutDate(updated.getWorkoutDate());
        existing.setNotes(updated.getNotes());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }

    public Map<String, Object> summary() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalWorkouts", repository.count());
        result.put("totalMinutes", repository.totalMinutes());
        result.put("totalCaloriesBurned", repository.totalCalories());
        return result;
    }
}
