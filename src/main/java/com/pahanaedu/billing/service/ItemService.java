package com.pahanaedu.billing.service;

import com.pahanaedu.billing.entity.Item;
import com.pahanaedu.billing.exception.BusinessRuleException;
import com.pahanaedu.billing.exception.ResourceNotFoundException;
import com.pahanaedu.billing.exception.ValidationException;
import com.pahanaedu.billing.repository.ItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing items and inventory operations.
 * Handles CRUD operations, stock management, and inventory reporting.
 */
@Service
@Transactional
public class ItemService {
    
    private static final Logger logger = LoggerFactory.getLogger(ItemService.class);
    
    private final ItemRepository itemRepository;
    private final NotificationService notificationService;
    
    @Autowired
    public ItemService(ItemRepository itemRepository, NotificationService notificationService) {
        this.itemRepository = itemRepository;
        this.notificationService = notificationService;
    }
    
    /**
     * Create a new item with validation
     * @param item the item to create
     * @return the created item
     * @throws ValidationException if validation fails
     */
    public Item createItem(Item item) {
        validateItem(item);
        
        logger.info("Creating new item: {}", item.getName());
        
        // Check for duplicate name
        if (itemRepository.existsByNameIgnoreCase(item.getName())) {
            throw new ValidationException("Item with name '" + item.getName() + "' already exists");
        }
        
        // Set default low stock threshold if not provided
        if (item.getLowStockThreshold() == null) {
            item.setLowStockThreshold(10);
        }
        
        Item savedItem = itemRepository.save(item);
        logger.info("Successfully created item with ID: {}", savedItem.getItemId());
        
        return savedItem;
    }
    
    /**
     * Update an existing item
     * @param itemId the ID of the item to update
     * @param updatedItem the updated item data
     * @return the updated item
     * @throws ResourceNotFoundException if item not found
     * @throws ValidationException if validation fails
     */
    public Item updateItem(Long itemId, Item updatedItem) {
        logger.info("Updating item with ID: {}", itemId);
        
        Item existingItem = findById(itemId);
        validateItem(updatedItem);
        
        // Check for duplicate name (excluding current item)
        Optional<Item> duplicateItem = itemRepository.findByNameIgnoreCase(updatedItem.getName());
        if (duplicateItem.isPresent() && !duplicateItem.get().getItemId().equals(itemId)) {
            throw new ValidationException("Item with name '" + updatedItem.getName() + "' already exists");
        }
        
        // Update fields
        existingItem.setName(updatedItem.getName());
        existingItem.setPrice(updatedItem.getPrice());
        existingItem.setStockQuantity(updatedItem.getStockQuantity());
        existingItem.setLowStockThreshold(updatedItem.getLowStockThreshold());
        
        Item savedItem = itemRepository.save(existingItem);
        logger.info("Successfully updated item with ID: {}", itemId);
        
        return savedItem;
    }
    
    /**
     * Find item by ID
     * @param itemId the item ID
     * @return the item
     * @throws ResourceNotFoundException if item not found
     */
    @Transactional(readOnly = true)
    public Item findById(Long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with ID: " + itemId));
    }
    
    /**
     * Find item by name (case insensitive)
     * @param name the item name
     * @return the item if found
     * @throws ResourceNotFoundException if item not found
     */
    @Transactional(readOnly = true)
    public Item findByName(String name) {
        return itemRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with name: " + name));
    }
    
    /**
     * Get all items with pagination
     * @param pageable pagination information
     * @return page of items
     */
    @Transactional(readOnly = true)
    public Page<Item> findAll(Pageable pageable) {
        return itemRepository.findAll(pageable);
    }
    
    /**
     * Search items by name with pagination
     * @param name partial name to search for
     * @param pageable pagination information
     * @return page of matching items
     */
    @Transactional(readOnly = true)
    public Page<Item> searchByName(String name, Pageable pageable) {
        return itemRepository.findByNameContainingIgnoreCase(name, pageable);
    }
    
    /**
     * Delete an item
     * @param itemId the item ID to delete
     * @throws ResourceNotFoundException if item not found
     * @throws BusinessRuleException if item has been used in bills
     */
    public void deleteItem(Long itemId) {
        logger.info("Deleting item with ID: {}", itemId);
        
        Item item = findById(itemId);
        
        // Check if item has been used in bills
        if (!item.getBillItems().isEmpty()) {
            throw new BusinessRuleException("Cannot delete item '" + item.getName() + 
                "' because it has been used in existing bills");
        }
        
        itemRepository.delete(item);
        logger.info("Successfully deleted item with ID: {}", itemId);
    }
    
    /**
     * Reduce stock quantity for billing operations
     * @param itemId the item ID
     * @param quantity the quantity to reduce
     * @throws ResourceNotFoundException if item not found
     * @throws BusinessRuleException if insufficient stock
     */
    public void reduceStock(Long itemId, Integer quantity) {
        logger.info("Reducing stock for item ID: {} by quantity: {}", itemId, quantity);
        
        if (quantity <= 0) {
            throw new ValidationException("Quantity to reduce must be positive");
        }
        
        Item item = findById(itemId);
        
        if (!item.hasAvailableStock(quantity)) {
            throw new BusinessRuleException("Insufficient stock for item '" + item.getName() + 
                "'. Available: " + item.getStockQuantity() + ", Required: " + quantity);
        }
        
        item.reduceStock(quantity);
        itemRepository.save(item);
        
        logger.info("Successfully reduced stock for item ID: {}. New stock: {}", itemId, item.getStockQuantity());
        
        // Log warning and send notification if item is now low stock
        if (item.isLowStock()) {
            logger.warn("Item '{}' is now low stock. Current stock: {}, Threshold: {}", 
                item.getName(), item.getStockQuantity(), item.getLowStockThreshold());
            
            // Send low stock notification
            try {
                String adminEmail = "admin@pahanaedu.com";
                notificationService.notifyLowStock(List.of(item), adminEmail);
            } catch (Exception e) {
                logger.warn("Failed to send low stock notification: {}", e.getMessage());
            }
        }
    }
    
    /**
     * Increase stock quantity (for restocking)
     * @param itemId the item ID
     * @param quantity the quantity to add
     * @throws ResourceNotFoundException if item not found
     * @throws ValidationException if quantity is invalid
     */
    public void increaseStock(Long itemId, Integer quantity) {
        logger.info("Increasing stock for item ID: {} by quantity: {}", itemId, quantity);
        
        if (quantity <= 0) {
            throw new ValidationException("Quantity to add must be positive");
        }
        
        Item item = findById(itemId);
        item.increaseStock(quantity);
        itemRepository.save(item);
        
        logger.info("Successfully increased stock for item ID: {}. New stock: {}", itemId, item.getStockQuantity());
    }
    
    /**
     * Check if item has sufficient stock
     * @param itemId the item ID
     * @param requiredQuantity the required quantity
     * @return true if sufficient stock available
     * @throws ResourceNotFoundException if item not found
     */
    @Transactional(readOnly = true)
    public boolean hasAvailableStock(Long itemId, Integer requiredQuantity) {
        Item item = findById(itemId);
        return item.hasAvailableStock(requiredQuantity);
    }
    
    /**
     * Get items with low stock based on their individual thresholds
     * @return list of low stock items
     */
    @Transactional(readOnly = true)
    public List<Item> getLowStockItems() {
        return itemRepository.findLowStockItems();
    }
    
    /**
     * Get items with stock below specified threshold
     * @param threshold the stock threshold
     * @return list of items with stock below threshold
     */
    @Transactional(readOnly = true)
    public List<Item> getItemsBelowThreshold(Integer threshold) {
        return itemRepository.findByStockQuantityLessThanEqual(threshold);
    }
    
    /**
     * Get out-of-stock items
     * @return list of items with zero stock
     */
    @Transactional(readOnly = true)
    public List<Item> getOutOfStockItems() {
        return itemRepository.findOutOfStockItems();
    }
    
    /**
     * Get count of low stock items
     * @return count of items with low stock
     */
    @Transactional(readOnly = true)
    public long getLowStockItemsCount() {
        return itemRepository.countLowStockItems();
    }
    
    /**
     * Get count of out-of-stock items
     * @return count of items with zero stock
     */
    @Transactional(readOnly = true)
    public long getOutOfStockItemsCount() {
        return itemRepository.countOutOfStockItems();
    }
    
    /**
     * Get total inventory value
     * @return total value of all items in inventory
     */
    @Transactional(readOnly = true)
    public BigDecimal getTotalInventoryValue() {
        return itemRepository.getTotalInventoryValue();
    }
    
    /**
     * Get items by price range
     * @param minPrice minimum price
     * @param maxPrice maximum price
     * @return list of items within price range
     */
    @Transactional(readOnly = true)
    public List<Item> getItemsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return itemRepository.findByPriceBetween(minPrice, maxPrice);
    }
    
    /**
     * Get items ordered by different criteria
     * @param sortBy sort criteria (name, price, stock)
     * @param pageable pagination information
     * @return page of sorted items
     */
    @Transactional(readOnly = true)
    public Page<Item> getItemsSorted(String sortBy, Pageable pageable) {
        return switch (sortBy.toLowerCase()) {
            case "name" -> itemRepository.findAllByOrderByNameAsc(pageable);
            case "price" -> itemRepository.findAllByOrderByPriceAsc(pageable);
            case "stock" -> itemRepository.findAllByOrderByStockQuantityAsc(pageable);
            default -> itemRepository.findAll(pageable);
        };
    }
    
    /**
     * Validate item data
     * @param item the item to validate
     * @throws ValidationException if validation fails
     */
    private void validateItem(Item item) {
        if (item == null) {
            throw new ValidationException("Item cannot be null");
        }
        
        if (item.getName() == null || item.getName().trim().isEmpty()) {
            throw new ValidationException("Item name is required");
        }
        
        if (item.getName().length() < 2 || item.getName().length() > 100) {
            throw new ValidationException("Item name must be between 2 and 100 characters");
        }
        
        if (item.getPrice() == null) {
            throw new ValidationException("Item price is required");
        }
        
        if (item.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Item price must be greater than 0");
        }
        
        if (item.getStockQuantity() == null) {
            throw new ValidationException("Stock quantity is required");
        }
        
        if (item.getStockQuantity() < 0) {
            throw new ValidationException("Stock quantity cannot be negative");
        }
        
        if (item.getLowStockThreshold() != null && item.getLowStockThreshold() < 0) {
            throw new ValidationException("Low stock threshold cannot be negative");
        }
    }
}