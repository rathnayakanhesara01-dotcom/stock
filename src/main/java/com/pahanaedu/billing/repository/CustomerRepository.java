package com.pahanaedu.billing.repository;

import com.pahanaedu.billing.entity.Customer;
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
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    /**
     * Find customer by account number
     * @param accountNumber the account number to search for
     * @return Optional containing the customer if found
     */
    Optional<Customer> findByAccountNumber(String accountNumber);
    
    /**
     * Check if account number already exists
     * @param accountNumber the account number to check
     * @return true if account number exists, false otherwise
     */
    boolean existsByAccountNumber(String accountNumber);
    
    /**
     * Search customers by name (case insensitive) with pagination
     * @param name partial name to search for
     * @param pageable pagination information
     * @return page of customers matching the search criteria
     */
    Page<Customer> findByNameContainingIgnoreCase(String name, Pageable pageable);
    
    /**
     * Search customers by account number containing with pagination
     * @param accountNumber partial account number to search for
     * @param pageable pagination information
     * @return page of customers matching the search criteria
     */
    Page<Customer> findByAccountNumberContaining(String accountNumber, Pageable pageable);
    
    /**
     * Search customers by name or account number (case insensitive) with pagination
     * @param searchTerm the search term to match against name or account number
     * @param pageable pagination information
     * @return page of customers matching the search criteria
     */
    @Query("SELECT c FROM Customer c WHERE " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.accountNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Customer> findByNameOrAccountNumberContainingIgnoreCase(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    /**
     * Find customers by phone number
     * @param phone the phone number to search for
     * @return list of customers with the specified phone number
     */
    List<Customer> findByPhone(String phone);
    
    /**
     * Find customers with units consumed greater than specified amount
     * @param unitsConsumed minimum units consumed
     * @return list of customers with high consumption
     */
    List<Customer> findByUnitsConsumedGreaterThan(BigDecimal unitsConsumed);
    
    /**
     * Find customers ordered by name
     * @param pageable pagination information
     * @return page of customers ordered by name
     */
    Page<Customer> findAllByOrderByNameAsc(Pageable pageable);
    
    /**
     * Find customers ordered by creation date (newest first)
     * @param pageable pagination information
     * @return page of customers ordered by creation date
     */
    Page<Customer> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    /**
     * Count customers by name containing (for search result count)
     * @param name partial name to search for
     * @return count of customers matching the search criteria
     */
    long countByNameContainingIgnoreCase(String name);
    
    /**
     * Find top customers by total billing amount
     * @param limit maximum number of customers to return
     * @return list of customers with highest billing amounts
     */
    @Query("SELECT c FROM Customer c LEFT JOIN c.bills b " +
           "GROUP BY c.customerId " +
           "ORDER BY COALESCE(SUM(b.totalAmount), 0) DESC")
    List<Customer> findTopCustomersByBillingAmount(Pageable pageable);
}