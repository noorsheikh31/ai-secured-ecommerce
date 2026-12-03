package com.example.auth_service.config;

import com.example.auth_service.model.User;
import com.example.auth_service.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

public class AdminSeeder implements CommandLineRunner {

    @Value("#{admin.email")
    private String adminEmail;

    @Value("#{admin.password")
    private String adminPassword;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public AdminSeeder(UserRepository userRepository,PasswordEncoder passwordEncoder){
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
    }
    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = new User(
                    "Tasmiya",
                    adminEmail,
                    passwordEncoder.encode(adminPassword),
                    "ADMIN");
            userRepository.save(admin);
            System.out.println("Admin user created: " + adminEmail);
        }
    }
}
