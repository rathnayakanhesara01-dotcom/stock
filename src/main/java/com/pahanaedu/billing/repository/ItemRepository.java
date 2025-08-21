package com.pahanaedu.billing.repository;

import com.pahanaedu.billing.entity.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    
    /**
     * Find item by name (case insensitive)
     * @param name the item name to search for
     * @return Optional containing the item if found
     */
    Optional<Item> findByNameIgnoreCase(String name);
    
    /**
     * Check if item name already exists (case insensitive)
     * @param name the item name to check
     * @return true if item name exists, false otherwise
     */
    boolean existsByNameIgnoreCase(String name);
    
    /**
     * Find items with low stock (stock quantity less than or equal to threshold)
     * @param threshold the stock threshold
     * @return list of items with low stock
     */
    List<Item> findByStockQuantityLessThanEqual(Integer threshold);
    
    /**
     * Find items with stock quantity less than their individual low stock threshold
     * @return list of items with low stock based on their individual thresholds
     */
    @Query("SELECT i FROM Item i WHERE i.stockQuantity <= i.lowStockThreshold")
    List<Item> findLowStockItems();
    
    /**
     * Find items with stock quantity greater than specified amount
     * @param stockQuantity minimum stock quantity
     * @return list of items with sufficient stock
     */
    List<Item> findByStockQuantityGreaterThan(Integer stockQuantity);
    
    /**
     * Find items with zero stock
     * @return list of out-of-stock items
     */
    List<Item> findByStockQuantityEquals(Integer stockQuantity);
    
    /**
     * Find out-of-stock items (stock quantity = 0)
     * @return list of out-of-stock items
     */
    default List<Item> findOutOfStockItems() {
        return findByStockQuantityEquals(0);
    }
    
    /**
     * Search items by name containing (case insensitive) with pagination
     * @param name partial name to search for
     * @param pageable pagination information
     * @return page of items matching the search criteria
     */
    Page<Item> findByNameContainingIgnoreCase(String name, Pageable pageable);
    
    /**
     * Find items by price range
     * @param minPrice minimum price
     * @param maxPrice maximum price
     * @return list of items within the price range
     */
    List<Item> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    /**
     * Find items ordered by name
     * @param pageable pagination information
     * @return page of items ordered by name
     */
    Page<Item> findAllByOrderByNameAsc(Pageable pageable);
    
    /**
     * Find items ordered by price (ascending)
     * @param pageable pagination information
     * @return page of items ordered by price
     */
    Page<Item> findAllByOrderByPriceAsc(Pageable pageable);
    
    /**
     * Find items ordered by stock quantity (ascending - lowest stock first)
     * @param pageable pagination information
     * @return page of items ordered by stock quantity
     */
    Page<Item> findAllByOrderByStockQuantityAsc(Pageable pageable);
    
    /**
     * Count items with low stock
     * @return count of items with low stock
     */
    @Query("SELECT COUNT(i) FROM Item i WHERE i.stockQuantity <= i.lowStockThreshold")
    long countLowStockItems();
    
    /**
     * Count out-of-stock items
     * @return count of out-of-stock items
     */
    long countByStockQuantityEquals(Integer stockQuantity);
    
    /**
     * Count out-of-stock items (convenience method)
     * @return count of out-of-stock items
     */
    default long countOutOfStockItems() {
        return countByStockQuantityEquals(0);
    }
    
    /**
     * Find items that have been used in bills (have bill items)
     * @return list of items that have been sold
     */
    @Query("SELECT DISTINCT i FROM Item i JOIN i.billItems bi")
    List<Item> findItemsWithSales();
    
    /**
     * Find items that have never been sold
     * @return list of items with no sales
     */
    @Query("SELECT i FROM Item i WHERE i.itemId NOT IN (SELECT DISTINCT bi.item.itemId FROM BillItem bi)")
    List<Item> findItemsWithoutSales();
    
    /**
     * Get total inventory value
     * @return total value of all items in inventory
     */
    @Query("SELECT COALESCE(SUM(i.price * i.stockQuantity), 0) FROM Item i")
    BigDecimal getTotalInventoryValue();
}