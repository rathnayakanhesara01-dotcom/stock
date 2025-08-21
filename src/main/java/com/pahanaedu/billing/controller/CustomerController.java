package com.pahanaedu.billing.controller;

import com.pahanaedu.billing.entity.Customer;
import com.pahanaedu.billing.exception.BusinessRuleException;
import com.pahanaedu.billing.exception.ResourceNotFoundException;
import com.pahanaedu.billing.exception.ValidationException;
import com.pahanaedu.billing.service.CustomerService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

/**
 * Controller for managing customer operations
 * Handles web requests for customer CRUD operations, search, and pagination
 */
@Controller
@RequestMapping("/customers")
public class CustomerController {
    
    private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);
    private static final int DEFAULT_PAGE_SIZE = 10;
    
    private final CustomerService customerService;
    
    @Autowired
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }
    
    /**
     * Display customer list with pagination and search
     * Requirements: 2.5, 2.6
     */
    @GetMapping
    public String listCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE + "") int size,
            @RequestParam(required = false) String search,
            Model model) {
        
        logger.debug("Listing customers - page: {}, size: {}, search: {}", page, size, search);
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Customer> customerPage;
            
            if (search != null && !search.trim().isEmpty()) {
                customerPage = customerService.searchCustomers(search.trim(), pageable);
                model.addAttribute("search", search.trim());
            } else {
                customerPage = customerService.getAllCustomers(pageable);
            }
            
            model.addAttribute("customers", customerPage);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", customerPage.getTotalPages());
            model.addAttribute("totalElements", customerPage.getTotalElements());
            model.addAttribute("size", size);
            model.addAttribute("hasContent", customerPage.hasContent());
            
            return "customers/list";
            
        } catch (Exception e) {
            logger.error("Error listing customers: {}", e.getMessage());
            model.addAttribute("error", "Error loading customers: " + e.getMessage());
            
            // Provide empty page to prevent template errors
            Page<Customer> emptyPage = Page.empty();
            model.addAttribute("customers", emptyPage);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", 0);
            model.addAttribute("totalElements", 0L);
            model.addAttribute("size", size);
            model.addAttribute("hasContent", false);
            
            return "customers/list";
        }
    }
    
    /**
     * Show form for adding new customer
     * Requirements: 2.1
     */
    @GetMapping("/add")
    public String showAddCustomerForm(Model model) {
        logger.debug("Showing add customer form");
        model.addAttribute("customer", new Customer());
        model.addAttribute("action", "add");
        return "customers/form";
    }
    
    /**
     * Process new customer creation
     * Requirements: 2.1, 2.2, 2.3, 2.4
     */
    @PostMapping("/add")
    public String addCustomer(
            @Valid @ModelAttribute Customer customer,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        logger.info("Adding new customer: {}", customer.getName());
        
        if (bindingResult.hasErrors()) {
            logger.warn("Validation errors when adding customer: {}", bindingResult.getAllErrors());
            model.addAttribute("action", "add");
            return "customers/form";
        }
        
        try {
            Customer savedCustomer = customerService.createCustomer(customer);
            logger.info("Successfully created customer: {}", savedCustomer.getAccountNumber());
            
            redirectAttributes.addFlashAttribute("success", 
                    "Customer created successfully with account number: " + savedCustomer.getAccountNumber());
            return "redirect:/customers";
            
        } catch (ValidationException e) {
            logger.warn("Validation error creating customer: {}", e.getMessage());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("action", "add");
            return "customers/form";
            
        } catch (BusinessRuleException e) {
            logger.error("Business rule error creating customer: {}", e.getMessage());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("action", "add");
            return "customers/form";
            
        } catch (Exception e) {
            logger.error("Unexpected error creating customer: {}", e.getMessage());
            model.addAttribute("error", "An unexpected error occurred. Please try again.");
            model.addAttribute("action", "add");
            return "customers/form";
        }
    }
    
    /**
     * Show form for editing existing customer
     * Requirements: 2.7
     */
    @GetMapping("/edit/{id}")
    public String showEditCustomerForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        logger.debug("Showing edit form for customer ID: {}", id);
        
        try {
            Customer customer = customerService.findCustomerById(id);
            model.addAttribute("customer", customer);
            model.addAttribute("action", "edit");
            return "customers/form";
            
        } catch (ResourceNotFoundException e) {
            logger.warn("Customer not found for editing: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/customers";
            
        } catch (Exception e) {
            logger.error("Error loading customer for editing: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Error loading customer: " + e.getMessage());
            return "redirect:/customers";
        }
    }
    
    /**
     * Process customer update
     * Requirements: 2.7
     */
    @PostMapping("/edit/{id}")
    public String updateCustomer(
            @PathVariable Long id,
            @Valid @ModelAttribute Customer customer,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        logger.info("Updating customer ID: {}", id);
        
        if (bindingResult.hasErrors()) {
            logger.warn("Validation errors when updating customer: {}", bindingResult.getAllErrors());
            model.addAttribute("action", "edit");
            return "customers/form";
        }
        
        try {
            Customer updatedCustomer = customerService.updateCustomer(id, customer);
            logger.info("Successfully updated customer: {}", updatedCustomer.getAccountNumber());
            
            redirectAttributes.addFlashAttribute("success", 
                    "Customer updated successfully: " + updatedCustomer.getName());
            return "redirect:/customers";
            
        } catch (ResourceNotFoundException e) {
            logger.warn("Customer not found for update: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/customers";
            
        } catch (ValidationException e) {
            logger.warn("Validation error updating customer: {}", e.getMessage());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("action", "edit");
            return "customers/form";
            
        } catch (BusinessRuleException e) {
            logger.error("Business rule error updating customer: {}", e.getMessage());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("action", "edit");
            return "customers/form";
            
        } catch (Exception e) {
            logger.error("Unexpected error updating customer: {}", e.getMessage());
            model.addAttribute("error", "An unexpected error occurred. Please try again.");
            model.addAttribute("action", "edit");
            return "customers/form";
        }
    }
    
    /**
     * View customer details
     * Requirements: 2.5
     */
    @GetMapping("/view/{id}")
    public String viewCustomer(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        logger.debug("Viewing customer details for ID: {}", id);
        
        try {
            Customer customer = customerService.findCustomerById(id);
            model.addAttribute("customer", customer);
            return "customers/view";
            
        } catch (ResourceNotFoundException e) {
            logger.warn("Customer not found for viewing: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/customers";
            
        } catch (Exception e) {
            logger.error("Error loading customer details: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Error loading customer: " + e.getMessage());
            return "redirect:/customers";
        }
    }
    
    /**
     * Delete customer
     * Requirements: 2.7
     */
    @PostMapping("/delete/{id}")
    public String deleteCustomer(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        logger.info("Deleting customer ID: {}", id);
        
        try {
            Customer customer = customerService.findCustomerById(id);
            String customerName = customer.getName();
            
            customerService.deleteCustomer(id);
            logger.info("Successfully deleted customer: {}", customerName);
            
            redirectAttributes.addFlashAttribute("success", 
                    "Customer deleted successfully: " + customerName);
            return "redirect:/customers";
            
        } catch (ResourceNotFoundException e) {
            logger.warn("Customer not found for deletion: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/customers";
            
        } catch (BusinessRuleException e) {
            logger.error("Business rule error deleting customer: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/customers";
            
        } catch (Exception e) {
            logger.error("Unexpected error deleting customer: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "An unexpected error occurred. Please try again.");
            return "redirect:/customers";
        }
    }
    
    /**
     * AJAX endpoint for customer search suggestions
     * Requirements: 2.6
     */
    @GetMapping("/search")
    @ResponseBody
    public Page<Customer> searchCustomersAjax(
            @RequestParam String term,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        
        logger.debug("AJAX search for customers with term: {}", term);
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            return customerService.searchCustomers(term, pageable);
        } catch (Exception e) {
            logger.error("Error in AJAX customer search: {}", e.getMessage());
            return Page.empty();
        }
    }
    
    /**
     * Update customer units consumed
     */
    @PostMapping("/update-units/{id}")
    public String updateUnitsConsumed(
            @PathVariable Long id,
            @RequestParam BigDecimal unitsConsumed,
            RedirectAttributes redirectAttributes) {
        
        logger.info("Updating units consumed for customer ID: {} to {}", id, unitsConsumed);
        
        try {
            Customer customer = customerService.updateUnitsConsumed(id, unitsConsumed);
            redirectAttributes.addFlashAttribute("success", 
                    "Units consumed updated successfully for " + customer.getName());
            return "redirect:/customers/view/" + id;
            
        } catch (ResourceNotFoundException e) {
            logger.warn("Customer not found for units update: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/customers";
            
        } catch (ValidationException e) {
            logger.warn("Validation error updating units consumed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/customers/view/" + id;
            
        } catch (Exception e) {
            logger.error("Unexpected error updating units consumed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "An unexpected error occurred. Please try again.");
            return "redirect:/customers/view/" + id;
        }
    }
    
    /**
     * Get customer by account number (AJAX endpoint)
     */
    @GetMapping("/by-account/{accountNumber}")
    @ResponseBody
    public Customer getCustomerByAccountNumber(@PathVariable String accountNumber) {
        logger.debug("Getting customer by account number: {}", accountNumber);
        
        try {
            return customerService.findCustomerByAccountNumber(accountNumber);
        } catch (ResourceNotFoundException e) {
            logger.warn("Customer not found with account number: {}", accountNumber);
            return null;
        } catch (Exception e) {
            logger.error("Error getting customer by account number: {}", e.getMessage());
            return null;
        }
    }
}