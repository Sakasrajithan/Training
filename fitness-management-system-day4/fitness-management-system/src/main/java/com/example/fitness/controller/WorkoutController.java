package com.example.fitness.controller;

import com.example.fitness.model.Workout;
import com.example.fitness.service.WorkoutService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Access rules live in SecurityConfig:
 *   GET / POST / PUT -> ADMIN or USER;  DELETE -> ADMIN only
 */
@RestController
@RequestMapping("/api/workouts")
public class WorkoutController {

    private final WorkoutService service;

    public WorkoutController(WorkoutService service) {
        this.service = service;
    }

    // GET /api/workouts?memberId=1&type=CARDIO  (both filters optional)
    @GetMapping
    public List<Workout> getAll(@RequestParam(required = false) Long memberId,
                                @RequestParam(required = false) String type) {
        return service.getAll(memberId, type);
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return service.summary(null);
    }

    @GetMapping("/{id}")
    public Workout getById(@PathVariable Long id) {
        return service.getById(id);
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
