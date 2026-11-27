package com.example.fitness.controller;

import com.example.fitness.model.Workout;
import com.example.fitness.service.WorkoutService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workouts")
public class WorkoutController {

    private final WorkoutService service;

    public WorkoutController(WorkoutService service) {
        this.service = service;
    }

    // GET /api/workouts or GET /api/workouts?type=CARDIO
    @GetMapping
    public List<Workout> getAll(@RequestParam(required = false) String type) {
        return service.getAll(type);
    }

    @GetMapping("/{id}")
    public Workout getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return service.summary();
    }

    @PostMapping
    public ResponseEntity<Workout> create(@Valid @RequestBody Workout workout) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(workout));
    }

    @PutMapping("/{id}")
    public Workout update(@PathVariable Long id, @Valid @RequestBody Workout workout) {
        return service.update(id, workout);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(Map.of("message", "Workout deleted successfully"));
    }
}
