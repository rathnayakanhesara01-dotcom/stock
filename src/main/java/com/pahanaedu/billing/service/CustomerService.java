package com.pahanaedu.billing.service;

import com.pahanaedu.billing.entity.Customer;
import com.pahanaedu.billing.exception.BusinessRuleException;
import com.pahanaedu.billing.exception.ResourceNotFoundException;
import com.pahanaedu.billing.exception.ValidationException;
import com.pahanaedu.billing.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Service class for managing customer operations
 * Handles CRUD operations, account number generation, validation, and business logic
 */
@Service
@Transactional
public class CustomerService {
    
    private static final Logger logger = LoggerFactory.getLogger(CustomerService.class);
    private static final String ACCOUNT_NUMBER_PREFIX = "PAH";
    private static final int MAX_ACCOUNT_GENERATION_ATTEMPTS = 10;
    
    private final CustomerRepository customerRepository;
    
    @Autowired
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    
    /**
     * Create a new customer with auto-generated account number
     * Requirements: 2.1, 2.2, 2.4
     */
    public Customer createCustomer(Customer customer) {
        // Validate customer data first
        validateCustomerData(customer);
        
        logger.info("Creating new customer: {}", customer.getName());
        
        // Generate unique account number
        String accountNumber = generateUniqueAccountNumber();
        customer.setAccountNumber(accountNumber);
        
        // Ensure units consumed is not null
        if (customer.getUnitsConsumed() == null) {
            customer.setUnitsConsumed(BigDecimal.ZERO);
        }
        
        try {
            Customer savedCustomer = customerRepository.save(customer);
            logger.info("Successfully created customer with account number: {}", accountNumber);
            return savedCustomer;
        } catch (Exception e) {
            logger.error("Error creating customer: {}", e.getMessage());
            throw new BusinessRuleException("Failed to create customer: " + e.getMessage(), e);
        }
    }
    
    /**
     * Update an existing customer
     * Requirements: 2.7
     */
    public Customer updateCustomer(Long customerId, Customer customerUpdates) {
        logger.info("Updating customer with ID: {}", customerId);
        
        Customer existingCustomer = findCustomerById(customerId);
        
        // Validate updated data
        validateCustomerData(customerUpdates);
        
        // Update fields (account number should not be changed)
        existingCustomer.setName(customerUpdates.getName());
        existingCustomer.setAddress(customerUpdates.getAddress());
        existingCustomer.setPhone(customerUpdates.getPhone());
        
        if (customerUpdates.getUnitsConsumed() != null) {
            existingCustomer.setUnitsConsumed(customerUpdates.getUnitsConsumed());
        }
        
        try {
            Customer updatedCustomer = customerRepository.save(existingCustomer);
            logger.info("Successfully updated customer: {}", updatedCustomer.getAccountNumber());
            return updatedCustomer;
        } catch (Exception e) {
            logger.error("Error updating customer: {}", e.getMessage());
            throw new BusinessRuleException("Failed to update customer: " + e.getMessage(), e);
        }
    }
    
    /**
     * Find customer by ID
     * Requirements: 2.5
     */
    @Transactional(readOnly = true)
    public Customer findCustomerById(Long customerId) {
        if (customerId == null) {
            throw new ValidationException("Customer ID cannot be null");
        }
        
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));
    }
    
    /**
     * Find customer by account number
     * Requirements: 2.6
     */
    @Transactional(readOnly = true)
    public Customer findCustomerByAccountNumber(String accountNumber) {
        if (!StringUtils.hasText(accountNumber)) {
            throw new ValidationException("Account number cannot be empty");
        }
        
        return customerRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with account number: " + accountNumber));
    }
    
    /**
     * Get all customers with pagination
     * Requirements: 2.5
     */
    @Transactional(readOnly = true)
    public Page<Customer> getAllCustomers(Pageable pageable) {
        logger.debug("Retrieving customers with pagination: {}", pageable);
        return customerRepository.findAllByOrderByNameAsc(pageable);
    }
    
    /**
     * Search customers by name or account number
     * Requirements: 2.6
     */
    @Transactional(readOnly = true)
    public Page<Customer> searchCustomers(String searchTerm, Pageable pageable) {
        if (!StringUtils.hasText(searchTerm)) {
            return getAllCustomers(pageable);
        }
        
        logger.debug("Searching customers with term: {}", searchTerm);
        return customerRepository.findByNameOrAccountNumberContainingIgnoreCase(searchTerm.trim(), pageable);
    }
    
    /**
     * Search customers by name only
     * Requirements: 2.6
     */
    @Transactional(readOnly = true)
    public Page<Customer> searchCustomersByName(String name, Pageable pageable) {
        if (!StringUtils.hasText(name)) {
            return getAllCustomers(pageable);
        }
        
        logger.debug("Searching customers by name: {}", name);
        return customerRepository.findByNameContainingIgnoreCase(name.trim(), pageable);
    }
    
    /**
     * Delete customer by ID
     * Requirements: 2.7
     */
    public void deleteCustomer(Long customerId) {
        logger.info("Deleting customer with ID: {}", customerId);
        
        Customer customer = findCustomerById(customerId);
        
        // Check if customer has any bills
        if (!customer.getBills().isEmpty()) {
            throw new BusinessRuleException("Cannot delete customer with existing bills. Customer has " + 
                    customer.getBills().size() + " bill(s).");
        }
        
        try {
            customerRepository.delete(customer);
            logger.info("Successfully deleted customer: {}", customer.getAccountNumber());
        } catch (Exception e) {
            logger.error("Error deleting customer: {}", e.getMessage());
            throw new BusinessRuleException("Failed to delete customer: " + e.getMessage(), e);
        }
    }
    
    /**
     * Check if account number exists
     * Requirements: 2.4
     */
    @Transactional(readOnly = true)
    public boolean accountNumberExists(String accountNumber) {
        if (!StringUtils.hasText(accountNumber)) {
            return false;
        }
        return customerRepository.existsByAccountNumber(accountNumber);
    }
    
    /**
     * Get customers with high consumption
     */
    @Transactional(readOnly = true)
    public List<Customer> getHighConsumptionCustomers(BigDecimal threshold) {
        if (threshold == null || threshold.compareTo(BigDecimal.ZERO) < 0) {
            threshold = BigDecimal.valueOf(1000); // Default threshold
        }
        
        return customerRepository.findByUnitsConsumedGreaterThan(threshold);
    }
    
    /**
     * Get top customers by billing amount
     */
    @Transactional(readOnly = true)
    public List<Customer> getTopCustomersByBillingAmount(int limit) {
        if (limit <= 0) {
            limit = 5; // Default to top 5
        }
        
        return customerRepository.findTopCustomersByBillingAmount(
                org.springframework.data.domain.PageRequest.of(0, limit));
    }
    
    /**
     * Update customer units consumed
     */
    public Customer updateUnitsConsumed(Long customerId, BigDecimal unitsConsumed) {
        if (unitsConsumed == null || unitsConsumed.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Units consumed must be non-negative");
        }
        
        Customer customer = findCustomerById(customerId);
        customer.setUnitsConsumed(unitsConsumed);
        
        return customerRepository.save(customer);
    }
    
    /**
     * Generate unique account number
     * Requirements: 2.1
     */
    private String generateUniqueAccountNumber() {
        String accountNumber;
        int attempts = 0;
        
        do {
            accountNumber = generateAccountNumber();
            attempts++;
            
            if (attempts > MAX_ACCOUNT_GENERATION_ATTEMPTS) {
                throw new BusinessRuleException("Unable to generate unique account number after " + 
                        MAX_ACCOUNT_GENERATION_ATTEMPTS + " attempts");
            }
        } while (accountNumberExists(accountNumber));
        
        return accountNumber;
    }
    
    /**
     * Generate account number with format: PAH + YYYYMMDD + 4-digit random number
     * Requirements: 2.1
     */
    private String generateAccountNumber() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int randomNum = ThreadLocalRandom.current().nextInt(1000, 9999);
        return ACCOUNT_NUMBER_PREFIX + dateStr + randomNum;
    }
    
    /**
     * Validate customer data
     * Requirements: 2.2, 2.3
     */
    private void validateCustomerData(Customer customer) {
        if (customer == null) {
            throw new ValidationException("Customer data cannot be null");
        }
        
        // Validate name
        if (!StringUtils.hasText(customer.getName())) {
            throw new ValidationException("Customer name is required");
        }
        
        if (customer.getName().trim().length() < 2 || customer.getName().trim().length() > 100) {
            throw new ValidationException("Customer name must be between 2 and 100 characters");
        }
        
        // Validate address
        if (!StringUtils.hasText(customer.getAddress())) {
            throw new ValidationException("Customer address is required");
        }
        
        if (customer.getAddress().trim().length() < 10 || customer.getAddress().trim().length() > 500) {
            throw new ValidationException("Customer address must be between 10 and 500 characters");
        }
        
        // Validate phone
        if (!StringUtils.hasText(customer.getPhone())) {
            throw new ValidationException("Customer phone number is required");
        }
        
        String phonePattern = "^[+]?[0-9]{10,15}$";
        if (!customer.getPhone().matches(phonePattern)) {
            throw new ValidationException("Phone number must be 10-15 digits and may start with +");
        }
        
        // Validate units consumed
        if (customer.getUnitsConsumed() != null && customer.getUnitsConsumed().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Units consumed cannot be negative");
        }
        
        // Check for duplicate phone numbers (business rule)
        if (customer.getCustomerId() == null) { // New customer
            List<Customer> existingCustomersWithPhone = customerRepository.findByPhone(customer.getPhone());
            if (!existingCustomersWithPhone.isEmpty()) {
                logger.warn("Duplicate phone number detected: {}", customer.getPhone());
                // This is a warning, not an error - multiple customers might share a phone
            }
        }
    }
}