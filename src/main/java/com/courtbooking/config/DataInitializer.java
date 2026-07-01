package com.courtbooking.config;

import com.courtbooking.entity.Role;
import com.courtbooking.entity.User;
import com.courtbooking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            userRepository.save(User.builder()
                    .username("admin")
                    .email("admin@courtbooking.com")
                    .password(passwordEncoder.encode("admin123"))
                    .fullName("System Admin")
                    .phone("0901234567")
                    .role(Role.ROLE_ADMIN)
                    .enabled(true)
                    .build());
        }

        if (!userRepository.existsByUsername("manager")) {
            userRepository.save(User.builder()
                    .username("manager")
                    .email("manager@courtbooking.com")
                    .password(passwordEncoder.encode("manager123"))
                    .fullName("Court Manager")
                    .phone("0907654321")
                    .role(Role.ROLE_MANAGER)
                    .enabled(true)
                    .build());
        }
    }
}
