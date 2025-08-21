package com.pahanaedu.billing.controller;

import com.pahanaedu.billing.entity.Bill;
import com.pahanaedu.billing.entity.Customer;
import com.pahanaedu.billing.service.BillService;
import com.pahanaedu.billing.service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/bills")
@PreAuthorize("hasRole('ADMIN')")
public class BillingController {
    
    private static final Logger logger = LoggerFactory.getLogger(BillingController.class);
    private static final int DEFAULT_PAGE_SIZE = 10;
    
    private final BillService billService;
    private final CustomerService customerService;
    
    @Autowired
    public BillingController(BillService billService, CustomerService customerService) {
        this.billService = billService;
        this.customerService = customerService;
    }

    /**
     * Redirect /bills -> /admin/bills
     */
    @GetMapping("/../bills") // trick to allow /bills outside /admin/bills
    public String redirectBills() {
        return "redirect:/admin/bills";
    }
    
    /**
     * Display all bills with pagination
     */
    @GetMapping
    public String listBills(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String status,
            Model model) {
        
        logger.info("Listing bills - page: {}, size: {}, sortBy: {}, sortDir: {}, status: {}", 
                   page, size, sortBy, sortDir, status);
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                   Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Bill> billsPage = billService.getAllBills(pageable);
        
        model.addAttribute("billsPage", billsPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        model.addAttribute("selectedStatus", status);
        model.addAttribute("billStatuses", Bill.BillStatus.values());
        model.addAttribute("pageTitle", "Manage Bills");
        
        return "admin/bills/list";
    }
    
    /**
     * View bill details
     */
    @GetMapping("/{id}")
    public String viewBill(@PathVariable Long id, Model model) {
        logger.info("Viewing bill details for ID: {}", id);
        
        Bill bill = billService.findById(id);
        model.addAttribute("bill", bill);
        model.addAttribute("pageTitle", "Bill Details - " + bill.getBillNumber());
        
        return "admin/bills/view";
    }
    
    /**
     * Update bill status
     */
    @PostMapping("/{id}/status")
    public String updateBillStatus(
            @PathVariable Long id,
            @RequestParam Bill.BillStatus status,
            RedirectAttributes redirectAttributes) {
        
        logger.info("Updating bill {} status to: {}", id, status);
        
        try {
            billService.updateBillStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Bill status updated successfully to " + status);
        } catch (Exception e) {
            logger.error("Error updating bill status: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error updating bill status: " + e.getMessage());
        }
        
        return "redirect:/admin/bills/" + id;
    }
    
    /**
     * Delete bill
     */
    @PostMapping("/{id}/delete")
    public String deleteBill(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        logger.info("Deleting bill with ID: {}", id);
        
        try {
            billService.deleteBill(id);
            redirectAttributes.addFlashAttribute("successMessage", "Bill deleted successfully");
        } catch (Exception e) {
            logger.error("Error deleting bill: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error deleting bill: " + e.getMessage());
        }
        
        return "redirect:/admin/bills";
    }
    
    /**
     * Show create bill form
     */
    @GetMapping("/create")
    public String showCreateBillForm(Model model) {
        logger.info("Showing create bill form");
        
        // Get all customers for the dropdown
        Pageable pageable = PageRequest.of(0, 1000, Sort.by("name").ascending());
        Page<Customer> customers = customerService.getAllCustomers(pageable);
        
        model.addAttribute("customers", customers.getContent());
        
        return "admin/bills/create";
    }
    
    /**
     * Create new bill
     */
    @PostMapping("/create")
    public String createBill(
            @RequestParam Long customerId,
            RedirectAttributes redirectAttributes) {
        
        logger.info("Creating new bill for customer ID: {}", customerId);
        
        try {
            Bill bill = billService.createBill(customerId);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Bill created successfully with number: " + bill.getBillNumber());
            return "redirect:/admin/bills/" + bill.getBillId();
        } catch (Exception e) {
            logger.error("Error creating bill: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Error creating bill: " + e.getMessage());
            return "redirect:/admin/bills/create";
        }
    }
}
