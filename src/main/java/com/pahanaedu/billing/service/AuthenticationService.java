package com.pahanaedu.billing.service;

import com.pahanaedu.billing.entity.User;
import com.pahanaedu.billing.entity.UserRole;
import com.pahanaedu.billing.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service for handling authentication operations including user validation,
 * session management, and authentication state management.
 */
@Service
@Transactional
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordService passwordService;

    public AuthenticationService(AuthenticationManager authenticationManager,
                               UserRepository userRepository,
                               PasswordService passwordService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordService = passwordService;
    }

    /**
     * Authenticate user with username and password
     * 
     * @param username the username
     * @param password the plain text password
     * @param request the HTTP request for session management
     * @return authentication result with user details
     * @throws AuthenticationException if authentication fails
     */
    public AuthenticationResult authenticate(String username, String password, HttpServletRequest request) 
            throws AuthenticationException {
        
        try {
            // Create authentication token
            UsernamePasswordAuthenticationToken authToken = 
                new UsernamePasswordAuthenticationToken(username, password);
            
            // Authenticate using Spring Security
            Authentication authentication = authenticationManager.authenticate(authToken);
            
            // Set authentication in security context
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // Store authentication in session
            HttpSession session = request.getSession(true);
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, 
                                SecurityContextHolder.getContext());
            
            // Get user details
            CustomUserDetailsService.CustomUserPrincipal principal = 
                (CustomUserDetailsService.CustomUserPrincipal) authentication.getPrincipal();
            
            User user = principal.getUser();
            
            return new AuthenticationResult(true, user, null, getRedirectUrl(user.getRole()));
            
        } catch (BadCredentialsException e) {
            return new AuthenticationResult(false, null, "Invalid username or password", null);
        } catch (AuthenticationException e) {
            return new AuthenticationResult(false, null, "Authentication failed: " + e.getMessage(), null);
        }
    }

    /**
     * Validate user credentials without creating a session
     * 
     * @param username the username
     * @param password the plain text password
     * @return true if credentials are valid, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean validateCredentials(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        
        if (userOpt.isEmpty()) {
            return false;
        }
        
        User user = userOpt.get();
        return passwordService.matches(password, user.getPasswordHash());
    }

    /**
     * Get the currently authenticated user
     * 
     * @return the current user or null if not authenticated
     */
    @Transactional(readOnly = true)
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.isAuthenticated() && 
            authentication.getPrincipal() instanceof CustomUserDetailsService.CustomUserPrincipal) {
            
            CustomUserDetailsService.CustomUserPrincipal principal = 
                (CustomUserDetailsService.CustomUserPrincipal) authentication.getPrincipal();
            
            return principal.getUser();
        }
        
        return null;
    }

    /**
     * Check if current user has a specific role
     * 
     * @param role the role to check
     * @return true if user has the role, false otherwise
     */
    public boolean hasRole(UserRole role) {
        User currentUser = getCurrentUser();
        return currentUser != null && currentUser.getRole() == role;
    }

    /**
     * Check if current user is authenticated
     * 
     * @return true if authenticated, false otherwise
     */
    public boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated() && 
               !"anonymousUser".equals(authentication.getPrincipal());
    }

    /**
     * Logout the current user
     * 
     * @param request the HTTP request
     */
    public void logout(HttpServletRequest request) {
        // Clear security context
        SecurityContextHolder.clearContext();
        
        // Invalidate session
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    /**
     * Get redirect URL based on user role
     * 
     * @param role the user role
     * @return the appropriate redirect URL
     */
    private String getRedirectUrl(UserRole role) {
        return switch (role) {
            case ADMIN -> "/admin/dashboard";
            case MANAGER -> "/manager/dashboard";
            case CLERK -> "/dashboard";
        };
    }

    /**
     * Result object for authentication operations
     */
    public static class AuthenticationResult {
        private final boolean success;
        private final User user;
        private final String errorMessage;
        private final String redirectUrl;

        public AuthenticationResult(boolean success, User user, String errorMessage, String redirectUrl) {
            this.success = success;
            this.user = user;
            this.errorMessage = errorMessage;
            this.redirectUrl = redirectUrl;
        }

        public boolean isSuccess() {
            return success;
        }

        public User getUser() {
            return user;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public String getRedirectUrl() {
            return redirectUrl;
        }
    }
}