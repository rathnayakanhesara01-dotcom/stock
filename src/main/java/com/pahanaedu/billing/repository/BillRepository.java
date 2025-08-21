package com.pahanaedu.billing.repository;

import com.pahanaedu.billing.entity.Bill;
import com.pahanaedu.billing.entity.Customer;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {
    
    Optional<Bill> findByBillNumber(String billNumber);
    
    List<Bill> findByCustomer(Customer customer);
    
    List<Bill> findByStatus(Bill.BillStatus status);
    
    List<Bill> findByCustomerCustomerId(Long customerId);
    
    List<Bill> findByStatusAndCustomerCustomerId(Bill.BillStatus status, Long customerId);
    
    @Query("SELECT b FROM Bill b WHERE DATE(b.createdAt) = :date")
    List<Bill> findByCreatedAtDate(@Param("date") LocalDate date);
    
    @Query("SELECT b FROM Bill b WHERE b.createdAt BETWEEN :startDate AND :endDate")
    List<Bill> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT SUM(b.totalAmount) FROM Bill b WHERE b.status = 'PAID' AND DATE(b.createdAt) = :date")
    BigDecimal getTotalSalesForDate(@Param("date") LocalDate date);
    
    @Query("SELECT SUM(b.totalAmount) FROM Bill b WHERE b.status = 'PAID' AND MONTH(b.createdAt) = :month AND YEAR(b.createdAt) = :year")
    BigDecimal getTotalSalesForMonth(@Param("month") int month, @Param("year") int year);
    
    @Query("SELECT SUM(b.totalAmount) FROM Bill b WHERE b.status = 'PAID'")
    BigDecimal getTotalSalesAmount();
    
    @Query("SELECT c, SUM(b.totalAmount) as total FROM Bill b JOIN b.customer c WHERE b.status = 'PAID' GROUP BY c ORDER BY total DESC")
    List<Object[]> getTopCustomersByBillingAmount();
    
    // New methods to resolve compilation errors
    @Query("SELECT DATE(b.createdAt) as date, COUNT(b) as count, SUM(b.totalAmount) as amount FROM Bill b WHERE b.status = 'PAID' AND DATE(b.createdAt) BETWEEN :startDate AND :endDate GROUP BY DATE(b.createdAt)")
    List<Object[]> getDailySalesReport(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT MONTH(b.createdAt) as month, COUNT(b) as count, SUM(b.totalAmount) as amount FROM Bill b WHERE b.status = 'PAID' AND YEAR(b.createdAt) = :year GROUP BY MONTH(b.createdAt)")
    List<Object[]> getMonthlySalesReport(@Param("year") int year);
    
    @Query("SELECT SUM(b.totalAmount) FROM Bill b WHERE b.status = 'PAID' AND DATE(b.createdAt) BETWEEN :startDate AND :endDate")
    BigDecimal getTotalSalesAmountByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT c, SUM(b.totalAmount) as total FROM Bill b JOIN b.customer c WHERE b.status = 'PAID' GROUP BY c ORDER BY total DESC")
    List<Object[]> getTopCustomersByBillingAmount(Pageable pageable);
    
    @Query("SELECT COUNT(b) FROM Bill b WHERE DATE(b.createdAt) BETWEEN :startDate AND :endDate")
    Long countByBillDateBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT SUM(b.totalAmount) FROM Bill b WHERE b.status = 'PAID' AND b.customer = :customer")
    BigDecimal getTotalSalesAmountByCustomer(@Param("customer") Customer customer);
}