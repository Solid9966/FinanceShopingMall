package com.hanaro.service;

import com.hanaro.entity.Role;
import com.hanaro.entity.User;
import com.hanaro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        userRepository.findByEmail("hanaro")
                .orElseGet(() -> userRepository.save(
                        User.builder()
                                .email("hanaro")
                                .password(passwordEncoder.encode("12345678"))
                                .nickname("관리자")
                                .role(Role.ROLE_ADMIN)
                                .build()
                ));
    }
}