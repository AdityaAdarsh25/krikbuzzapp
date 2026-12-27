package com.example.AIOpen.Krikbuzz.auth.service;

import com.example.AIOpen.Krikbuzz.auth.entity.Role;
import com.example.AIOpen.Krikbuzz.auth.entity.User;
import com.example.AIOpen.Krikbuzz.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class AdminSeeder implements ApplicationRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.email}")
    private String email;

    @Value("${admin.password}")
    private String password;

    @Override
    public void run(ApplicationArguments args) {
        if (password.isBlank()) {
            log.warn("ADMIN_PASSWORD not set, skipping admin seed");
            return;
        }
        if (userRepository.existsByEmail(email)) return;

        userRepository.save(User.builder()
                .name("Admin")
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(Role.admin)
                .build());
    }

}
