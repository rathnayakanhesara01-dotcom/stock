package com.pahanaedu.billing.controller;

import com.pahanaedu.billing.entity.User;
import com.pahanaedu.billing.entity.UserRole;
import com.pahanaedu.billing.repository.UserRepository;
import com.pahanaedu.billing.service.AuthenticationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.Optional;

/**
 * Controller for managing user operations in the admin panel
 */
@Controller
@RequestMapping("/admin/users")
public class UserController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private static final int DEFAULT_PAGE_SIZE = 10;
    
    private final UserRepository userRepository;
    private final AuthenticationService authenticationService;
    private final BCryptPasswordEncoder passwordEncoder;
    
    public UserController(UserRepository userRepository, 
                         AuthenticationService authenticationService,
                         BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.authenticationService = authenticationService;
        this.passwordEncoder = passwordEncoder;
    }
    
    /**
     * Display the user management page with pagination
     */
    @GetMapping
    public String listUsers(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(defaultValue = "username") String sortBy,
                           @RequestParam(defaultValue = "asc") String sortDir,
                           @RequestParam(required = false) String search,
                           Model model) {
        
        try {
            // Create sort object
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            
            // Create pageable object
            Pageable pageable = PageRequest.of(page, size, sort);
            
            // Get users with pagination
            Page<User> userPage;
            if (search != null && !search.trim().isEmpty()) {
                userPage = userRepository.findByUsernameContainingIgnoreCase(search.trim(), pageable);
                model.addAttribute("search", search);
            } else {
                userPage = userRepository.findAll(pageable);
            }
            
            // Add attributes to model
            model.addAttribute("users", userPage.getContent());
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", userPage.getTotalPages());
            model.addAttribute("totalElements", userPage.getTotalElements());
            model.addAttribute("sortBy", sortBy);
            model.addAttribute("sortDir", sortDir);
            model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
            model.addAttribute("size", size);
            
            // Add user roles for dropdown
            model.addAttribute("userRoles", UserRole.values());
            
            // Add current user info
            var currentUser = authenticationService.getCurrentUser();
            if (currentUser != null) {
                model.addAttribute("currentUser", currentUser);
            }
            
            logger.info("Retrieved {} users for page {}", userPage.getContent().size(), page);
            return "admin/users/list";
            
        } catch (Exception e) {
            logger.error("Error retrieving users: ", e);
            model.addAttribute("error", "Error retrieving users: " + e.getMessage());
            return "admin/users/list";
        }
    }
    
    /**
     * Show form for creating a new user
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("userRoles", UserRole.values());
        model.addAttribute("isEdit", false);
        return "admin/users/form";
    }
    
    /**
     * Handle user creation
     */
    @PostMapping
    public String createUser(@Valid @ModelAttribute User user,
                           BindingResult result,
                           @RequestParam String password,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            model.addAttribute("userRoles", UserRole.values());
            model.addAttribute("isEdit", false);
            return "admin/users/form";
        }
        
        try {
            // Check if username already exists
            if (userRepository.findByUsername(user.getUsername()).isPresent()) {
                result.rejectValue("username", "error.user", "Username already exists");
                model.addAttribute("userRoles", UserRole.values());
                model.addAttribute("isEdit", false);
                return "admin/users/form";
            }
            
            // Encode password and save user
            user.setPasswordHash(passwordEncoder.encode(password));
            userRepository.save(user);
            
            logger.info("Created new user: {}", user.getUsername());
            redirectAttributes.addFlashAttribute("success", "User created successfully!");
            return "redirect:/admin/users";
            
        } catch (Exception e) {
            logger.error("Error creating user: ", e);
            model.addAttribute("error", "Error creating user: " + e.getMessage());
            model.addAttribute("userRoles", UserRole.values());
            model.addAttribute("isEdit", false);
            return "admin/users/form";
        }
    }
    
    /**
     * Show form for editing an existing user
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Optional<User> userOpt = userRepository.findById(id);
            if (userOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "User not found");
                return "redirect:/admin/users";
            }
            
            model.addAttribute("user", userOpt.get());
            model.addAttribute("userRoles", UserRole.values());
            model.addAttribute("isEdit", true);
            return "admin/users/form";
            
        } catch (Exception e) {
            logger.error("Error retrieving user for edit: ", e);
            redirectAttributes.addFlashAttribute("error", "Error retrieving user: " + e.getMessage());
            return "redirect:/admin/users";
        }
    }
    
    /**
     * Handle user update
     */
    @PostMapping("/{id}")
    public String updateUser(@PathVariable Long id,
                           @Valid @ModelAttribute User user,
                           BindingResult result,
                           @RequestParam(required = false) String password,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            model.addAttribute("userRoles", UserRole.values());
            model.addAttribute("isEdit", true);
            return "admin/users/form";
        }
        
        try {
            Optional<User> existingUserOpt = userRepository.findById(id);
            if (existingUserOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "User not found");
                return "redirect:/admin/users";
            }
            
            User existingUser = existingUserOpt.get();
            
            // Check if username is being changed and if it already exists
            if (!existingUser.getUsername().equals(user.getUsername())) {
                if (userRepository.findByUsername(user.getUsername()).isPresent()) {
                    result.rejectValue("username", "error.user", "Username already exists");
                    model.addAttribute("userRoles", UserRole.values());
                    model.addAttribute("isEdit", true);
                    return "admin/users/form";
                }
            }
            
            // Update user fields
            existingUser.setUsername(user.getUsername());
            existingUser.setRole(user.getRole());
            
            // Update password if provided
            if (password != null && !password.trim().isEmpty()) {
                existingUser.setPasswordHash(passwordEncoder.encode(password));
            }
            
            userRepository.save(existingUser);
            
            logger.info("Updated user: {}", existingUser.getUsername());
            redirectAttributes.addFlashAttribute("success", "User updated successfully!");
            return "redirect:/admin/users";
            
        } catch (Exception e) {
            logger.error("Error updating user: ", e);
            model.addAttribute("error", "Error updating user: " + e.getMessage());
            model.addAttribute("userRoles", UserRole.values());
            model.addAttribute("isEdit", true);
            return "admin/users/form";
        }
    }
    
    /**
     * Handle user deletion
     */
    @PostMapping("/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<User> userOpt = userRepository.findById(id);
            if (userOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "User not found");
                return "redirect:/admin/users";
            }
            
            User user = userOpt.get();
            
            // Prevent deletion of current user
            var currentUser = authenticationService.getCurrentUser();
            if (currentUser != null && currentUser.getUserId().equals(id)) {
                redirectAttributes.addFlashAttribute("error", "Cannot delete your own account");
                return "redirect:/admin/users";
            }
            
            userRepository.delete(user);
            
            logger.info("Deleted user: {}", user.getUsername());
            redirectAttributes.addFlashAttribute("success", "User deleted successfully!");
            return "redirect:/admin/users";
            
        } catch (Exception e) {
            logger.error("Error deleting user: ", e);
            redirectAttributes.addFlashAttribute("error", "Error deleting user: " + e.getMessage());
            return "redirect:/admin/users";
        }
    }
}