package com.example.fitness.security;

import com.example.fitness.model.AppUser;
import com.example.fitness.model.Member;
import com.example.fitness.model.Workout;
import com.example.fitness.repository.AppUserRepository;
import com.example.fitness.repository.MemberRepository;
import com.example.fitness.repository.WorkoutRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

/** Seeds demo login accounts and sample data the first time the app starts. */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(AppUserRepository users, MemberRepository members,
                               WorkoutRepository workouts, PasswordEncoder encoder) {
        return args -> {
            if (users.findByUsername("admin").isEmpty()) {
                users.save(new AppUser("admin", encoder.encode("admin123"), "ROLE_ADMIN"));
            }
            if (users.findByUsername("user").isEmpty()) {
                users.save(new AppUser("user", encoder.encode("user123"), "ROLE_USER"));
            }

            if (members.count() == 0) {
                Member arun = members.save(member("Arun Kumar", "arun@example.com", 24, 175.0, 78.5, "WEIGHT_LOSS"));
                Member priya = members.save(member("Priya Sharma", "priya@example.com", 27, 162.0, 55.0, "STAY_FIT"));

                workouts.save(workout(arun.getId(), "Morning Run", "CARDIO", 30, 300, LocalDate.now().minusDays(2), "5 km around the park"));
                workouts.save(workout(arun.getId(), "Chest Day", "STRENGTH", 45, 250, LocalDate.now().minusDays(1), "Bench press and push-ups"));
                workouts.save(workout(priya.getId(), "Sunrise Yoga", "YOGA", 40, 150, LocalDate.now(), "Flexibility focus"));
            }

            System.out.println(">>> Demo accounts ready: admin/admin123 (ADMIN), user/user123 (USER)");
        };
    }

    private Member member(String name, String email, int age, double height, double weight, String goal) {
        Member m = new Member();
        m.setFullName(name);
        m.setEmail(email);
        m.setAge(age);
        m.setHeightCm(height);
        m.setWeightKg(weight);
        m.setGoal(goal);
        return m;
    }

    private Workout workout(Long memberId, String name, String type, int minutes, int calories,
                            LocalDate date, String notes) {
        Workout w = new Workout();
        w.setMemberId(memberId);
        w.setName(name);
        w.setType(type);
        w.setDurationMinutes(minutes);
        w.setCaloriesBurned(calories);
        w.setWorkoutDate(date);
        w.setNotes(notes);
        return w;
    }
}
