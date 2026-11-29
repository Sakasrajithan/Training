package com.example.student.security;

import com.example.student.model.AppUser;
import com.example.student.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Creates two demo login accounts the first time the app starts. */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedUsers(AppUserRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.findByUsername("admin").isEmpty()) {
                repo.save(new AppUser("admin", encoder.encode("admin123"), "ROLE_ADMIN"));
            }
            if (repo.findByUsername("user").isEmpty()) {
                repo.save(new AppUser("user", encoder.encode("user123"), "ROLE_USER"));
            }
            System.out.println(">>> Demo accounts ready: admin/admin123 (ADMIN), user/user123 (USER)");
        };
    }
}
