package com.pahanaedu.billing.controller;

import com.pahanaedu.billing.entity.User;
import com.pahanaedu.billing.entity.UserRole;
import com.pahanaedu.billing.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {
    
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);
    private final UserRepository userRepository;
    
    public TestController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    @GetMapping("/create-admin")
    public String createAdmin() {
        try {
            // Delete existing admin1 if exists
            userRepository.findByUsername("admin1").ifPresent(userRepository::delete);
            
            // Create new admin user
            User admin = new User();
            admin.setUsername("admin1");
            admin.setPasswordHash(encoder.encode("123456"));
            admin.setRole(UserRole.ADMIN);
            
            userRepository.save(admin);
            
            return "Admin user created successfully! Username: admin1, Password: 123456";
        } catch (Exception e) {
            return "Error creating admin: " + e.getMessage();
        }
    }
    
    @GetMapping("/list-users")
    public String listUsers() {
        StringBuilder result = new StringBuilder("Users in database:\n");
        userRepository.findAll().forEach(user -> 
            result.append("Username: ").append(user.getUsername())
                  .append(", Role: ").append(user.getRole()).append("\n"));
        return result.toString();
    }
}