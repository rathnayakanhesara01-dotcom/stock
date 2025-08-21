package com.pahanaedu.billing.service.impl;

import com.pahanaedu.billing.dto.UserDto;
import com.pahanaedu.billing.entity.User;
import com.pahanaedu.billing.entity.UserRole;

import com.pahanaedu.billing.repository.UserRepository;
import com.pahanaedu.billing.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.ResourceUtils;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User registerNewUserAccount(UserDto userDto) {
        User user = new User();
        user.setUsername(userDto.getUsername());
        String encodedPassword = passwordEncoder.encode(userDto.getPassword());
        user.setPasswordHash(encodedPassword);
        user.setRole(UserRole.valueOf(userDto.getRole().toUpperCase()));
        
        // Save to database
        User savedUser = userRepository.save(user);
        
        // Append to data.sql file for persistence
        try {
            appendUserToDataSql(userDto.getUsername(), encodedPassword, userDto.getRole().toUpperCase());
        } catch (IOException e) {
            // Log the error but don't fail the registration
            System.err.println("Failed to append user to data.sql: " + e.getMessage());
        }
        
        return savedUser;
    }
    
    private void appendUserToDataSql(String username, String passwordHash, String role) throws IOException {
        try {
            // Get the data.sql file path
            String resourcePath = "src/main/resources/data.sql";
            File dataFile = new File(resourcePath);
            
            if (!dataFile.exists()) {
                // Try alternative path
                dataFile = new File("src/main/resources/data.sql");
                if (!dataFile.exists()) {
                    throw new IOException("data.sql file not found");
                }
            }
            
            // Create the SQL insert statement
            String insertStatement = String.format(
                "\n-- User added via signup on %s\n" +
                "INSERT INTO users (username, password_hash, role, created_at, updated_at) VALUES\n" +
                "('%s', '%s', '%s', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);\n",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                username, passwordHash, role
            );
            
            // Append to the file
            Files.write(Paths.get(dataFile.getAbsolutePath()), 
                       insertStatement.getBytes(), 
                       StandardOpenOption.APPEND);
                       
        } catch (Exception e) {
            throw new IOException("Failed to append user to data.sql: " + e.getMessage(), e);
        }
    }
}