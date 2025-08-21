package com.pahanaedu.billing.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.pahanaedu.billing.dto.UserDto;
import com.pahanaedu.billing.service.UserService;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/signup")
public class SignupController {

    private final UserService userService;

    public SignupController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String showSignupForm(Model model) {
        model.addAttribute("user", new UserDto());
        return "signup"; // This will resolve to src/main/resources/templates/signup.html
    }

    @PostMapping
    public String processSignup(@Valid UserDto userDto, BindingResult result) {
        if (result.hasErrors()) {
            return "signup";
        }
        userService.registerNewUserAccount(userDto);
        return "redirect:/signup?success"; // Redirect to signup page with success message
    }
}