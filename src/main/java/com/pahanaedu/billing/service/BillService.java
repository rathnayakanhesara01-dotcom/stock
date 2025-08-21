package com.pahanaedu.billing.service;

import com.pahanaedu.billing.entity.Bill;
import com.pahanaedu.billing.entity.Customer;
import com.pahanaedu.billing.exception.ResourceNotFoundException;
import com.pahanaedu.billing.repository.BillRepository;
import com.pahanaedu.billing.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Transactional
public class BillService {
    
    private static final Logger logger = LoggerFactory.getLogger(BillService.class);
    private static final String BILL_NUMBER_PREFIX = "BILL";
    
    private final BillRepository billRepository;
    private final CustomerRepository customerRepository;
    
    @Autowired
    public BillService(BillRepository billRepository, CustomerRepository customerRepository) {
        this.billRepository = billRepository;
        this.customerRepository = customerRepository;
    }
    
    /**
     * Get all bills with pagination
     */
    @Transactional(readOnly = true)
    public Page<Bill> getAllBills(Pageable pageable) {
        logger.info("Getting all bills with pagination: {}", pageable);
        return billRepository.findAll(pageable);
    }
    
    /**
     * Find bill by ID
     */
    @Transactional(readOnly = true)
    public Bill findById(Long billId) {
        logger.info("Finding bill by ID: {}", billId);
        return billRepository.findById(billId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found with ID: " + billId));
    }
    
    /**
     * Find bills by customer
     */
    @Transactional(readOnly = true)
    public List<Bill> findByCustomer(Long customerId) {
        logger.info("Finding bills for customer ID: {}", customerId);
        return billRepository.findByCustomerCustomerId(customerId);
    }
    
    /**
     * Find bills by status
     */
    @Transactional(readOnly = true)
    public List<Bill> findByStatus(Bill.BillStatus status) {
        logger.info("Finding bills by status: {}", status);
        return billRepository.findByStatus(status);
    }
    
    /**
     * Create a new bill
     */
    public Bill createBill(Long customerId) {
        logger.info("Creating new bill for customer ID: {}", customerId);
        
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));
        
        Bill bill = new Bill(customer);
        bill.setBillNumber(generateBillNumber());
        bill.setStatus(Bill.BillStatus.PENDING);
        bill.setDueDate(LocalDateTime.now().plusDays(30)); // 30 days due date
        
        Bill savedBill = billRepository.save(bill);
        logger.info("Created bill with ID: {} and number: {}", savedBill.getBillId(), savedBill.getBillNumber());
        
        return savedBill;
    }
    
    /**
     * Update bill status
     */
    public Bill updateBillStatus(Long billId, Bill.BillStatus status) {
        logger.info("Updating bill {} status to: {}", billId, status);
        
        Bill bill = findById(billId);
        bill.setStatus(status);
        
        Bill updatedBill = billRepository.save(bill);
        logger.info("Updated bill {} status to: {}", billId, status);
        
        return updatedBill;
    }
    
    /**
     * Delete bill
     */
    public void deleteBill(Long billId) {
        logger.info("Deleting bill with ID: {}", billId);
        
        Bill bill = findById(billId);
        billRepository.delete(bill);
        
        logger.info("Successfully deleted bill with ID: {}", billId);
    }
    
    /**
     * Generate unique bill number
     */
    private String generateBillNumber() {
        // Use shorter timestamp format: yyMMddHHmmss (12 digits) + 2-digit random
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmss"));
        int randomSuffix = ThreadLocalRandom.current().nextInt(10, 99);
        return BILL_NUMBER_PREFIX + timestamp + randomSuffix; // BILL + 12 + 2 = 18 characters
    }
}