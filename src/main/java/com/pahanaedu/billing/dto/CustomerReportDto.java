package com.pahanaedu.billing.dto;

import com.pahanaedu.billing.entity.Customer;

import java.math.BigDecimal;

/**
 * DTO for customer analytics report data
 */
public class CustomerReportDto {
    
    private Customer customer;
    private BigDecimal totalBillingAmount;
    private Long totalBillCount;
    
    public CustomerReportDto() {}
    
    public CustomerReportDto(Customer customer, BigDecimal totalBillingAmount) {
        this.customer = customer;
        this.totalBillingAmount = totalBillingAmount;
    }
    
    public CustomerReportDto(Customer customer, BigDecimal totalBillingAmount, Long totalBillCount) {
        this.customer = customer;
        this.totalBillingAmount = totalBillingAmount;
        this.totalBillCount = totalBillCount;
    }
    
    // Getters and setters
    public Customer getCustomer() {
        return customer;
    }
    
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    
    public BigDecimal getTotalBillingAmount() {
        return totalBillingAmount;
    }
    
    public void setTotalBillingAmount(BigDecimal totalBillingAmount) {
        this.totalBillingAmount = totalBillingAmount;
    }
    
    public Long getTotalBillCount() {
        return totalBillCount;
    }
    
    public void setTotalBillCount(Long totalBillCount) {
        this.totalBillCount = totalBillCount;
    }
    
    @Override
    public String toString() {
        return "CustomerReportDto{" +
                "customer=" + (customer != null ? customer.getName() : "null") +
                ", totalBillingAmount=" + totalBillingAmount +
                ", totalBillCount=" + totalBillCount +
                '}';
    }
}