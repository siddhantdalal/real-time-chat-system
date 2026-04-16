package com.chatplatform.authservice.config;

import com.chatplatform.authservice.entity.User;
import com.chatplatform.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Users already seeded, skipping...");
            return;
        }

        String encodedPassword = passwordEncoder.encode("password123");

        List<User> users = List.of(
                User.builder()
                        .email("alice@chat.com")
                        .password(encodedPassword)
                        .firstName("Alice")
                        .lastName("Johnson")
                        .build(),
                User.builder()
                        .email("bob@chat.com")
                        .password(encodedPassword)
                        .firstName("Bob")
                        .lastName("Smith")
                        .build(),
                User.builder()
                        .email("charlie@chat.com")
                        .password(encodedPassword)
                        .firstName("Charlie")
                        .lastName("Brown")
                        .build(),
                User.builder()
                        .email("admin@chat.com")
                        .password(encodedPassword)
                        .firstName("Admin")
                        .lastName("User")
                        .build()
        );

        userRepository.saveAll(users);
        log.info("Seeded {} demo users", users.size());
    }
}
