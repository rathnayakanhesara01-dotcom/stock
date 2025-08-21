package com.pahanaedu.billing.dto;

import com.pahanaedu.billing.entity.Item;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for inventory report data
 */
public class InventoryReportDto {
    
    private List<Item> lowStockItems;
    private List<Item> outOfStockItems;
    private Long totalItemCount;
    private BigDecimal totalInventoryValue;
    private Long lowStockCount;
    private Long outOfStockCount;
    
    public InventoryReportDto() {}
    
    public InventoryReportDto(List<Item> lowStockItems, List<Item> outOfStockItems, 
                             Long totalItemCount, BigDecimal totalInventoryValue) {
        this.lowStockItems = lowStockItems;
        this.outOfStockItems = outOfStockItems;
        this.totalItemCount = totalItemCount;
        this.totalInventoryValue = totalInventoryValue;
        this.lowStockCount = (long) lowStockItems.size();
        this.outOfStockCount = (long) outOfStockItems.size();
    }
    
    // Getters and setters
    public List<Item> getLowStockItems() {
        return lowStockItems;
    }
    
    public void setLowStockItems(List<Item> lowStockItems) {
        this.lowStockItems = lowStockItems;
        this.lowStockCount = lowStockItems != null ? (long) lowStockItems.size() : 0L;
    }
    
    public List<Item> getOutOfStockItems() {
        return outOfStockItems;
    }
    
    public void setOutOfStockItems(List<Item> outOfStockItems) {
        this.outOfStockItems = outOfStockItems;
        this.outOfStockCount = outOfStockItems != null ? (long) outOfStockItems.size() : 0L;
    }
    
    public Long getTotalItemCount() {
        return totalItemCount;
    }
    
    public void setTotalItemCount(Long totalItemCount) {
        this.totalItemCount = totalItemCount;
    }
    
    public BigDecimal getTotalInventoryValue() {
        return totalInventoryValue;
    }
    
    public void setTotalInventoryValue(BigDecimal totalInventoryValue) {
        this.totalInventoryValue = totalInventoryValue;
    }
    
    public Long getLowStockCount() {
        return lowStockCount;
    }
    
    public void setLowStockCount(Long lowStockCount) {
        this.lowStockCount = lowStockCount;
    }
    
    public Long getOutOfStockCount() {
        return outOfStockCount;
    }
    
    public void setOutOfStockCount(Long outOfStockCount) {
        this.outOfStockCount = outOfStockCount;
    }
    
    @Override
    public String toString() {
        return "InventoryReportDto{" +
                "totalItemCount=" + totalItemCount +
                ", totalInventoryValue=" + totalInventoryValue +
                ", lowStockCount=" + lowStockCount +
                ", outOfStockCount=" + outOfStockCount +
                '}';
    }
}