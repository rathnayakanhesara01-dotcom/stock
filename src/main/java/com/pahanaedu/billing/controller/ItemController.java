package com.pahanaedu.billing.controller;

import com.pahanaedu.billing.entity.Item;
import com.pahanaedu.billing.exception.BusinessRuleException;
import com.pahanaedu.billing.exception.ResourceNotFoundException;
import com.pahanaedu.billing.exception.ValidationException;
import com.pahanaedu.billing.service.ItemService;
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
import java.util.List;

/**
 * Controller for managing item operations and inventory tracking
 * Handles web requests for item CRUD operations, stock management, and inventory reporting
 */
@Controller
@RequestMapping("/items")
public class ItemController {
    
    private static final Logger logger = LoggerFactory.getLogger(ItemController.class);
    private static final int DEFAULT_PAGE_SIZE = 10;
    
    private final ItemService itemService;
    
    @Autowired
    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }
    
    /**
     * Display item list with pagination, search, and sorting
     * Requirements: 3.3
     */
    @GetMapping
    public String listItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE + "") int size,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "name") String sortBy,
            Model model) {
        
        logger.debug("Listing items - page: {}, size: {}, search: {}, sortBy: {}", page, size, search, sortBy);
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Item> itemPage;
            
            if (search != null && !search.trim().isEmpty()) {
                itemPage = itemService.searchByName(search.trim(), pageable);
                model.addAttribute("search", search.trim());
            } else {
                itemPage = itemService.getItemsSorted(sortBy, pageable);
            }
            
            // Get inventory statistics
            long lowStockCount = itemService.getLowStockItemsCount();
            long outOfStockCount = itemService.getOutOfStockItemsCount();
            BigDecimal totalInventoryValue = itemService.getTotalInventoryValue();
            
            model.addAttribute("items", itemPage);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", itemPage.getTotalPages());
            model.addAttribute("totalElements", itemPage.getTotalElements());
            model.addAttribute("size", size);
            model.addAttribute("sortBy", sortBy);
            model.addAttribute("lowStockCount", lowStockCount);
            model.addAttribute("outOfStockCount", outOfStockCount);
            model.addAttribute("totalInventoryValue", totalInventoryValue);
            
            return "items/list";
            
        } catch (Exception e) {
            logger.error("Error listing items: {}", e.getMessage());
            model.addAttribute("error", "Error loading items: " + e.getMessage());
            return "items/list";
        }
    }
    
    /**
     * Show form for adding new item
     * Requirements: 3.1
     */
    @GetMapping("/add")
    public String showAddItemForm(Model model) {
        logger.debug("Showing add item form");
        model.addAttribute("item", new Item());
        model.addAttribute("action", "add");
        return "items/form";
    }
    
    /**
     * Process new item creation
     * Requirements: 3.1, 3.2, 7.1, 7.4, 7.5
     */
    @PostMapping("/add")
    public String addItem(
            @Valid @ModelAttribute Item item,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        logger.info("Adding new item: {}", item.getName());
        
        if (bindingResult.hasErrors()) {
            logger.warn("Validation errors when adding item: {}", bindingResult.getAllErrors());
            model.addAttribute("action", "add");
            return "items/form";
        }
        
        try {
            Item savedItem = itemService.createItem(item);
            logger.info("Successfully created item: {}", savedItem.getName());
            
            redirectAttributes.addFlashAttribute("success", 
                    "Item created successfully: " + savedItem.getName());
            return "redirect:/items";
            
        } catch (ValidationException e) {
            logger.warn("Validation error creating item: {}", e.getMessage());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("action", "add");
            return "items/form";
            
        } catch (BusinessRuleException e) {
            logger.error("Business rule error creating item: {}", e.getMessage());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("action", "add");
            return "items/form";
            
        } catch (Exception e) {
            logger.error("Unexpected error creating item: {}", e.getMessage());
            model.addAttribute("error", "An unexpected error occurred. Please try again.");
            model.addAttribute("action", "add");
            return "items/form";
        }
    }
    
    /**
     * Show form for editing existing item
     * Requirements: 3.2
     */
    @GetMapping("/edit/{id}")
    public String showEditItemForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        logger.debug("Showing edit form for item ID: {}", id);
        
        try {
            Item item = itemService.findById(id);
            model.addAttribute("item", item);
            model.addAttribute("action", "edit");
            return "items/form";
            
        } catch (ResourceNotFoundException e) {
            logger.warn("Item not found for editing: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/items";
            
        } catch (Exception e) {
            logger.error("Error loading item for editing: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Error loading item: " + e.getMessage());
            return "redirect:/items";
        }
    }
    
    /**
     * Process item update
     * Requirements: 3.2, 7.1, 7.4, 7.5
     */
    @PostMapping("/edit/{id}")
    public String updateItem(
            @PathVariable Long id,
            @Valid @ModelAttribute Item item,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        logger.info("Updating item ID: {}", id);
        
        if (bindingResult.hasErrors()) {
            logger.warn("Validation errors when updating item: {}", bindingResult.getAllErrors());
            model.addAttribute("action", "edit");
            return "items/form";
        }
        
        try {
            Item updatedItem = itemService.updateItem(id, item);
            logger.info("Successfully updated item: {}", updatedItem.getName());
            
            redirectAttributes.addFlashAttribute("success", 
                    "Item updated successfully: " + updatedItem.getName());
            return "redirect:/items";
            
        } catch (ResourceNotFoundException e) {
            logger.warn("Item not found for update: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/items";
            
        } catch (ValidationException e) {
            logger.warn("Validation error updating item: {}", e.getMessage());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("action", "edit");
            return "items/form";
            
        } catch (BusinessRuleException e) {
            logger.error("Business rule error updating item: {}", e.getMessage());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("action", "edit");
            return "items/form";
            
        } catch (Exception e) {
            logger.error("Unexpected error updating item: {}", e.getMessage());
            model.addAttribute("error", "An unexpected error occurred. Please try again.");
            model.addAttribute("action", "edit");
            return "items/form";
        }
    }
    
    /**
     * View item details with stock information
     * Requirements: 3.3
     */
    @GetMapping("/view/{id}")
    public String viewItem(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        logger.debug("Viewing item details for ID: {}", id);
        
        try {
            Item item = itemService.findById(id);
            model.addAttribute("item", item);
            model.addAttribute("isLowStock", item.isLowStock());
            return "items/view";
            
        } catch (ResourceNotFoundException e) {
            logger.warn("Item not found for viewing: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/items";
            
        } catch (Exception e) {
            logger.error("Error loading item details: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Error loading item: " + e.getMessage());
            return "redirect:/items";
        }
    }
    
    /**
     * Delete item
     * Requirements: 3.4
     */
    @PostMapping("/delete/{id}")
    public String deleteItem(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        logger.info("Deleting item ID: {}", id);
        
        try {
            Item item = itemService.findById(id);
            String itemName = item.getName();
            
            itemService.deleteItem(id);
            logger.info("Successfully deleted item: {}", itemName);
            
            redirectAttributes.addFlashAttribute("success", 
                    "Item deleted successfully: " + itemName);
            return "redirect:/items";
            
        } catch (ResourceNotFoundException e) {
            logger.warn("Item not found for deletion: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/items";
            
        } catch (BusinessRuleException e) {
            logger.error("Business rule error deleting item: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/items";
            
        } catch (Exception e) {
            logger.error("Unexpected error deleting item: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "An unexpected error occurred. Please try again.");
            return "redirect:/items";
        }
    }
    
    /**
     * Update item stock quantity
     * Requirements: 3.6
     */
    @PostMapping("/update-stock/{id}")
    public String updateStock(
            @PathVariable Long id,
            @RequestParam Integer stockQuantity,
            @RequestParam String operation,
            RedirectAttributes redirectAttributes) {
        
        logger.info("Updating stock for item ID: {} - operation: {}, quantity: {}", id, operation, stockQuantity);
        
        try {
            if (stockQuantity <= 0) {
                throw new ValidationException("Stock quantity must be positive");
            }
            
            Item item = itemService.findById(id);
            String itemName = item.getName();
            
            if ("increase".equals(operation)) {
                itemService.increaseStock(id, stockQuantity);
                redirectAttributes.addFlashAttribute("success", 
                        "Stock increased successfully for " + itemName + ". Added: " + stockQuantity);
            } else if ("decrease".equals(operation)) {
                itemService.reduceStock(id, stockQuantity);
                redirectAttributes.addFlashAttribute("success", 
                        "Stock reduced successfully for " + itemName + ". Reduced: " + stockQuantity);
            } else {
                throw new ValidationException("Invalid operation: " + operation);
            }
            
            return "redirect:/items/view/" + id;
            
        } catch (ResourceNotFoundException e) {
            logger.warn("Item not found for stock update: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/items";
            
        } catch (ValidationException | BusinessRuleException e) {
            logger.warn("Error updating stock: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/items/view/" + id;
            
        } catch (Exception e) {
            logger.error("Unexpected error updating stock: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "An unexpected error occurred. Please try again.");
            return "redirect:/items/view/" + id;
        }
    }
    
    /**
     * Display inventory reports
     * Requirements: 3.5
     */
    @GetMapping("/reports")
    public String showInventoryReports(Model model) {
        logger.debug("Showing inventory reports");
        
        try {
            List<Item> lowStockItems = itemService.getLowStockItems();
            List<Item> outOfStockItems = itemService.getOutOfStockItems();
            BigDecimal totalInventoryValue = itemService.getTotalInventoryValue();
            long totalItems = itemService.findAll(PageRequest.of(0, 1)).getTotalElements();
            
            model.addAttribute("lowStockItems", lowStockItems);
            model.addAttribute("outOfStockItems", outOfStockItems);
            model.addAttribute("totalInventoryValue", totalInventoryValue);
            model.addAttribute("totalItems", totalItems);
            model.addAttribute("lowStockCount", lowStockItems.size());
            model.addAttribute("outOfStockCount", outOfStockItems.size());
            
            return "items/reports";
            
        } catch (Exception e) {
            logger.error("Error loading inventory reports: {}", e.getMessage());
            model.addAttribute("error", "Error loading reports: " + e.getMessage());
            return "items/reports";
        }
    }
    
    /**
     * AJAX endpoint for item search suggestions
     * Requirements: 3.3
     */
    @GetMapping("/search")
    @ResponseBody
    public Page<Item> searchItemsAjax(
            @RequestParam String term,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        
        logger.debug("AJAX search for items with term: {}", term);
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            return itemService.searchByName(term, pageable);
        } catch (Exception e) {
            logger.error("Error in AJAX item search: {}", e.getMessage());
            return Page.empty();
        }
    }
    
    /**
     * Get item by ID (AJAX endpoint for billing)
     */
    @GetMapping("/api/{id}")
    @ResponseBody
    public Item getItemById(@PathVariable Long id) {
        logger.debug("Getting item by ID: {}", id);
        
        try {
            return itemService.findById(id);
        } catch (ResourceNotFoundException e) {
            logger.warn("Item not found with ID: {}", id);
            return null;
        } catch (Exception e) {
            logger.error("Error getting item by ID: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Check item stock availability (AJAX endpoint for billing)
     */
    @GetMapping("/check-stock/{id}")
    @ResponseBody
    public boolean checkStockAvailability(@PathVariable Long id, @RequestParam Integer quantity) {
        logger.debug("Checking stock availability for item ID: {} with quantity: {}", id, quantity);
        
        try {
            return itemService.hasAvailableStock(id, quantity);
        } catch (Exception e) {
            logger.error("Error checking stock availability: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Get low stock items (AJAX endpoint)
     */
    @GetMapping("/low-stock")
    @ResponseBody
    public List<Item> getLowStockItems() {
        logger.debug("Getting low stock items");
        
        try {
            return itemService.getLowStockItems();
        } catch (Exception e) {
            logger.error("Error getting low stock items: {}", e.getMessage());
            return List.of();
        }
    }
    
    /**
     * Get items by price range (AJAX endpoint)
     */
    @GetMapping("/price-range")
    @ResponseBody
    public List<Item> getItemsByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {
        
        logger.debug("Getting items by price range: {} - {}", minPrice, maxPrice);
        
        try {
            return itemService.getItemsByPriceRange(minPrice, maxPrice);
        } catch (Exception e) {
            logger.error("Error getting items by price range: {}", e.getMessage());
            return List.of();
        }
    }
}