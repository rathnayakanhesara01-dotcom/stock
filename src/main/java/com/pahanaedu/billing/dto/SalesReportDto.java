package com.pahanaedu.billing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO for sales report data
 */
public class SalesReportDto {
    
    private LocalDate date;
    private Long billCount;
    private BigDecimal totalAmount;
    
    public SalesReportDto() {}
    
    public SalesReportDto(LocalDate date, Long billCount, BigDecimal totalAmount) {
        this.date = date;
        this.billCount = billCount;
        this.totalAmount = totalAmount;
    }
    
    // Getters and setters
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public Long getBillCount() {
        return billCount;
    }
    
    public void setBillCount(Long billCount) {
        this.billCount = billCount;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    @Override
    public String toString() {
        return "SalesReportDto{" +
                "date=" + date +
                ", billCount=" + billCount +
                ", totalAmount=" + totalAmount +
                '}';
    }
}