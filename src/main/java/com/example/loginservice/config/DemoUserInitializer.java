package com.example.loginservice.config;

import com.example.loginservice.model.User;
import com.example.loginservice.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DemoUserInitializer {

    @Bean
    CommandLineRunner seedDemoUser(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("alice").isEmpty()) {
                userRepository.save(new User("alice", passwordEncoder.encode("secret")));
            }
        };
    }
}
