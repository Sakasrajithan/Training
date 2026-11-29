package com.example.fitness.service;

import com.example.fitness.exception.ResourceNotFoundException;
import com.example.fitness.model.Workout;
import com.example.fitness.repository.MemberRepository;
import com.example.fitness.repository.WorkoutRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final MemberRepository memberRepository;

    public WorkoutService(WorkoutRepository workoutRepository, MemberRepository memberRepository) {
        this.workoutRepository = workoutRepository;
        this.memberRepository = memberRepository;
    }

    public List<Workout> getAll(Long memberId, String type) {
        boolean hasType = type != null && !type.isBlank();
        if (memberId != null && hasType) {
            return workoutRepository.findByMemberIdAndTypeIgnoreCase(memberId, type);
        }
        if (memberId != null) {
            return workoutRepository.findByMemberId(memberId);
        }
        if (hasType) {
            return workoutRepository.findByTypeIgnoreCase(type);
        }
        return workoutRepository.findAll();
    }

    public Workout getById(Long id) {
        return workoutRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workout not found with id " + id));
    }

    public Workout create(Workout workout) {
        ensureMemberExists(workout.getMemberId());
        workout.setId(null);
        return workoutRepository.save(workout);
    }

    public Workout update(Long id, Workout updated) {
        Workout existing = getById(id);
        ensureMemberExists(updated.getMemberId());
        existing.setMemberId(updated.getMemberId());
        existing.setName(updated.getName());
        existing.setType(updated.getType());
        existing.setDurationMinutes(updated.getDurationMinutes());
        existing.setCaloriesBurned(updated.getCaloriesBurned());
        existing.setWorkoutDate(updated.getWorkoutDate());
        existing.setNotes(updated.getNotes());
        return workoutRepository.save(existing);
    }

    public void delete(Long id) {
        workoutRepository.delete(getById(id));
    }

    /** Summary for one member, or for everyone when memberId is null. */
    public Map<String, Object> summary(Long memberId) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (memberId != null) {
            ensureMemberExists(memberId);
            result.put("memberId", memberId);
            result.put("totalWorkouts", workoutRepository.countByMemberId(memberId));
            result.put("totalMinutes", workoutRepository.totalMinutesByMember(memberId));
            result.put("totalCaloriesBurned", workoutRepository.totalCaloriesByMember(memberId));
        } else {
            result.put("totalWorkouts", workoutRepository.count());
            result.put("totalMinutes", workoutRepository.totalMinutes());
            result.put("totalCaloriesBurned", workoutRepository.totalCalories());
        }
        return result;
    }

    private void ensureMemberExists(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id " + memberId);
        }
    }
}
