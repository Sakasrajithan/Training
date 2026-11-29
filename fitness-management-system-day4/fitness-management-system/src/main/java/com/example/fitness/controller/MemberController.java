package com.example.fitness.controller;

import com.example.fitness.model.Member;
import com.example.fitness.service.MemberService;
import com.example.fitness.service.WorkoutService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Access rules live in SecurityConfig:
 *   GET -> ADMIN or USER;  POST / PUT / DELETE -> ADMIN only
 */
@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;
    private final WorkoutService workoutService;

    public MemberController(MemberService memberService, WorkoutService workoutService) {
        this.memberService = memberService;
        this.workoutService = workoutService;
    }

    @GetMapping
    public List<Member> getAll(@RequestParam(required = false) String goal) {
        return memberService.getAll(goal);
    }

    @GetMapping("/{id}")
    public Member getById(@PathVariable Long id) {
        return memberService.getById(id);
    }

    // Totals (workouts, minutes, calories) for one member
    @GetMapping("/{id}/summary")
    public Map<String, Object> memberSummary(@PathVariable Long id) {
        return workoutService.summary(id);
    }

    @PostMapping
    public ResponseEntity<Member> create(@Valid @RequestBody Member member) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.create(member));
    }

    @PutMapping("/{id}")
    public Member update(@PathVariable Long id, @Valid @RequestBody Member member) {
        return memberService.update(id, member);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        memberService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Member and their workouts deleted successfully"));
    }
}
