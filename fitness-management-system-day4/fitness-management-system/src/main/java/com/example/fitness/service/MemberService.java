package com.example.fitness.service;

import com.example.fitness.exception.ResourceNotFoundException;
import com.example.fitness.model.Member;
import com.example.fitness.repository.MemberRepository;
import com.example.fitness.repository.WorkoutRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final WorkoutRepository workoutRepository;

    public MemberService(MemberRepository memberRepository, WorkoutRepository workoutRepository) {
        this.memberRepository = memberRepository;
        this.workoutRepository = workoutRepository;
    }

    public List<Member> getAll(String goal) {
        if (goal != null && !goal.isBlank()) {
            return memberRepository.findByGoalIgnoreCase(goal);
        }
        return memberRepository.findAll();
    }

    public Member getById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id " + id));
    }

    public Member create(Member member) {
        member.setId(null);
        return memberRepository.save(member);
    }

    public Member update(Long id, Member updated) {
        Member existing = getById(id);
        existing.setFullName(updated.getFullName());
        existing.setEmail(updated.getEmail());
        existing.setAge(updated.getAge());
        existing.setHeightCm(updated.getHeightCm());
        existing.setWeightKg(updated.getWeightKg());
        existing.setGoal(updated.getGoal());
        return memberRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Member existing = getById(id);
        workoutRepository.deleteByMemberId(id);   // remove the member's workouts too
        memberRepository.delete(existing);
    }
}
