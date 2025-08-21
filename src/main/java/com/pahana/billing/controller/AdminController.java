package com.pahana.billing.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @GetMapping("/bills")
    public String bills() {
        // This should be handled by BillingController at /admin/bills
        // Remove this method or change the mapping
        return "redirect:/admin/bills";
    }

    @GetMapping("/settings")
    public String settings(Model model) {
        model.addAttribute("pageTitle", "System Settings");
        return "admin/settings";
    }

    @GetMapping("/logs")
    public String logs(Model model) {
        model.addAttribute("pageTitle", "System Logs");
        return "admin/logs";
    }
    @GetMapping("/reports-redirect")
public String reportsRedirect() {
    return "redirect:/admin/reports";
}

}