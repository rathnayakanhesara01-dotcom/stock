package com.pahanaedu.billing.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "stock_transaction_items")
public class StockTransactionItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_item_id")
    private Long transactionItemId;
    
    @Column(nullable = false)
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
    
    @Column(precision = 10, scale = 2)
    @DecimalMin(value = "0.0", message = "Price cannot be negative")
    private BigDecimal price;
    
    @Column(name = "unit_price", precision = 10, scale = 2)
    @DecimalMin(value = "0.0", message = "Unit price cannot be negative")
    private BigDecimal unitPrice;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false)
    private StockTransaction stockTransaction;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;
    
    public StockTransactionItem() {}
    
    public StockTransactionItem(Integer quantity, BigDecimal price, Item item) {
        this.quantity = quantity;
        this.price = price;
        this.unitPrice = price;
        this.item = item;
    }
    
    // Getters and setters
    public Long getTransactionItemId() { return transactionItemId; }
    public void setTransactionItemId(Long transactionItemId) { this.transactionItemId = transactionItemId; }
    
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public StockTransaction getStockTransaction() { return stockTransaction; }
    public void setStockTransaction(StockTransaction stockTransaction) { this.stockTransaction = stockTransaction; }
    
    public Item getItem() { return item; }
    public void setItem(Item item) { this.item = item; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StockTransactionItem that = (StockTransactionItem) o;
        return Objects.equals(transactionItemId, that.transactionItemId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(transactionItemId);
    }
    
    @Override
    public String toString() {
        return "StockTransactionItem{" +
                "transactionItemId=" + transactionItemId +
                ", quantity=" + quantity +
                ", price=" + price +
                ", item=" + (item != null ? item.getName() : "null") +
                '}';
    }
}