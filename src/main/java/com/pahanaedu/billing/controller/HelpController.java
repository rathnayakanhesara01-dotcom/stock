package com.pahanaedu.billing.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller for handling help and documentation requests.
 * Provides static content endpoints for user guidance and system documentation.
 */
@Controller
@RequestMapping("/help")
public class HelpController {

    /**
     * Display the main help page with comprehensive usage instructions.
     * 
     * @param model the model to add attributes to
     * @param authentication the current user authentication
     * @return the help template name
     */
    @GetMapping
    public String showHelp(Model model, Authentication authentication) {
        if (authentication != null) {
            model.addAttribute("user", authentication.getPrincipal());
            model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
        }
        return "help/index";
    }

    /**
     * Display help for customer management features.
     * 
     * @param model the model to add attributes to
     * @param authentication the current user authentication
     * @return the customer help template name
     */
    @GetMapping("/customers")
    public String showCustomerHelp(Model model, Authentication authentication) {
        if (authentication != null) {
            model.addAttribute("user", authentication.getPrincipal());
            model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
        }
        return "help/customers";
    }

    /**
     * Display help for inventory management features.
     * 
     * @param model the model to add attributes to
     * @param authentication the current user authentication
     * @return the inventory help template name
     */
    @GetMapping("/inventory")
    public String showInventoryHelp(Model model, Authentication authentication) {
        if (authentication != null) {
            model.addAttribute("user", authentication.getPrincipal());
            model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
        }
        return "help/inventory";
    }

    /**
     * Display help for billing features.
     * 
     * @param model the model to add attributes to
     * @param authentication the current user authentication
     * @return the billing help template name
     */
    @GetMapping("/billing")
    public String showBillingHelp(Model model, Authentication authentication) {
        if (authentication != null) {
            model.addAttribute("user", authentication.getPrincipal());
            model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
        }
        return "help/billing";
    }

    /**
     * Display help for reports and analytics features.
     * 
     * @param model the model to add attributes to
     * @param authentication the current user authentication
     * @return the reports help template name
     */
    @GetMapping("/reports")
    public String showReportsHelp(Model model, Authentication authentication) {
        if (authentication != null) {
            model.addAttribute("user", authentication.getPrincipal());
            model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
        }
        return "help/reports";
    }
}