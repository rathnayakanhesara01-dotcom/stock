package com.pahanaedu.billing.controller;

import com.pahanaedu.billing.entity.User;
import com.pahanaedu.billing.entity.UserRole;
import com.pahanaedu.billing.service.AuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller for handling authentication-related requests including login and logout.
 */
@Controller
public class AuthController {

    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    /**
     * Display the login page
     * 
     * @param error optional error parameter
     * @param logout optional logout parameter
     * @param expired optional expired parameter
     * @param invalid optional invalid parameter
     * @param model the model for the view
     * @return the login view name
     */
    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                           @RequestParam(value = "logout", required = false) String logout,
                           @RequestParam(value = "expired", required = false) String expired,
                           @RequestParam(value = "invalid", required = false) String invalid,
                           Model model) {
        
        // If user is already authenticated, redirect to appropriate dashboard
        if (authenticationService.isAuthenticated()) {
            var currentUser = authenticationService.getCurrentUser();
            if (currentUser != null) {
                return switch (currentUser.getRole()) {
                    case ADMIN -> "redirect:/admin/dashboard";
                    case MANAGER -> "redirect:/manager/dashboard";
                    case CLERK -> "redirect:/dashboard";
                };
            }
        }

        // Add error messages to model
        if (error != null) {
            model.addAttribute("error", "Invalid username or password. Please try again.");
        }
        
        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully.");
        }
        
        if (expired != null) {
            model.addAttribute("error", "Your session has expired. Please log in again.");
        }
        
        if (invalid != null) {
            model.addAttribute("error", "Invalid session. Please log in again.");
        }

        return "auth/login";
    }

    /**
     * Handle login form submission
     * This method is primarily for custom handling if needed,
     * but Spring Security handles the actual authentication
     * 
     * @param username the username
     * @param password the password
     * @param request the HTTP request
     * @param redirectAttributes for flash messages
     * @return redirect to appropriate page
     */
    @PostMapping("/login")
    public String processLogin(@RequestParam String username,
                              @RequestParam String password,
                              HttpServletRequest request,
                              RedirectAttributes redirectAttributes) {
        
        // This method is called only if Spring Security authentication fails
        // or if we need custom login processing
        
        try {
            AuthenticationService.AuthenticationResult result = 
                authenticationService.authenticate(username, password, request);
            
            if (result.isSuccess()) {
                return "redirect:" + result.getRedirectUrl();
            } else {
                redirectAttributes.addFlashAttribute("error", result.getErrorMessage());
                return "redirect:/login?error=true";
            }
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Login failed. Please try again.");
            return "redirect:/login?error=true";
        }
    }

    /**
     * Handle logout
     * 
     * @param request the HTTP request
     * @param response the HTTP response
     * @param redirectAttributes for flash messages
     * @return redirect to login page
     */
    @PostMapping("/logout")
    public String logout(HttpServletRequest request, 
                        HttpServletResponse response,
                        RedirectAttributes redirectAttributes) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null) {
            // Use Spring Security's logout handler
            new SecurityContextLogoutHandler().logout(request, response, authentication);
        }
        
        redirectAttributes.addFlashAttribute("message", "You have been logged out successfully.");
        return "redirect:/login?logout=true";
    }

    /**
     * Handle access denied errors
     * 
     * @param model the model for the view
     * @return the access denied view
     */
    @GetMapping("/error/403")
    public String accessDenied(Model model) {
        model.addAttribute("errorTitle", "Access Denied");
        model.addAttribute("errorMessage", "You don't have permission to access this resource.");
        return "error/403";
    }

    /**
     * Default dashboard redirect based on user role
     * 
     * @return redirect to appropriate dashboard
     */
    @GetMapping("/")
    public String home() {
        if (authenticationService.isAuthenticated()) {
            var currentUser = authenticationService.getCurrentUser();
            if (currentUser != null) {
                return switch (currentUser.getRole()) {
                    case ADMIN -> "redirect:/admin/dashboard";
                    case MANAGER -> "redirect:/manager/dashboard";
                    case CLERK -> "redirect:/dashboard";
                };
            }
        }
        return "redirect:/login";
    }

    /**
     * Default dashboard for clerks
     * 
     * @param model the model for the view
     * @return the dashboard view
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        var currentUser = authenticationService.getCurrentUser();
        if (currentUser != null) {
            model.addAttribute("user", currentUser);
            model.addAttribute("userRole", currentUser.getRole().getDisplayName());
        }
        return "dashboard/index";
    }

    /**
     * Admin dashboard
     * 
     * @param model the model for the view
     * @return the admin dashboard view
     */
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        var currentUser = authenticationService.getCurrentUser();
        if (currentUser != null) {
            model.addAttribute("user", currentUser);
            model.addAttribute("userRole", currentUser.getRole().getDisplayName());
        }
        return "dashboard/admin";
    }

    /**
     * Manager dashboard
     * 
     * @param model the model for the view
     * @return the manager dashboard view
     */
    @GetMapping("/manager/dashboard")
    public String managerDashboard(Model model) {
        var currentUser = authenticationService.getCurrentUser();
        if (currentUser != null) {
            model.addAttribute("user", currentUser);
            model.addAttribute("userRole", currentUser.getRole().getDisplayName());
        }
        return "dashboard/manager";
    }
}