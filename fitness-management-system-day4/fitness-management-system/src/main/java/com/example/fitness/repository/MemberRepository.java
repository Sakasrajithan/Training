package com.example.fitness.repository;

import com.example.fitness.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {
    List<Member> findByGoalIgnoreCase(String goal);
}
