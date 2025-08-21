package com.pahanaedu.billing.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "stock_transactions")
public class StockTransaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private Long transactionId;
    
    @Column(name = "transaction_number", unique = true, nullable = false, length = 20)
    private String transactionNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType transactionType;
    
    @Column(name = "total_amount", precision = 10, scale = 2)
    @DecimalMin(value = "0.0", message = "Total amount cannot be negative")
    private BigDecimal totalAmount = BigDecimal.ZERO;
    
    @Column(length = 500)
    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionStatus status = TransactionStatus.PENDING;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    @OneToMany(mappedBy = "stockTransaction", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StockTransactionItem> transactionItems = new ArrayList<>();
    
    public enum TransactionType {
        PURCHASE,
        SALE,
        ADJUSTMENT,
        RETURN
    }
    
    public enum TransactionStatus {
        PENDING,
        COMPLETED,
        CANCELLED
    }
    
    public StockTransaction() {}
    
    public StockTransaction(TransactionType transactionType, Customer customer) {
        this.transactionType = transactionType;
        this.customer = customer;
    }
    
    // Getters and setters
    public Long getTransactionId() { return transactionId; }
    public void setTransactionId(Long transactionId) { this.transactionId = transactionId; }
    
    public String getTransactionNumber() { return transactionNumber; }
    public void setTransactionNumber(String transactionNumber) { this.transactionNumber = transactionNumber; }
    
    public TransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(TransactionType transactionType) { this.transactionType = transactionType; }
    
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    public TransactionStatus getStatus() { return status; }
    public void setStatus(TransactionStatus status) { this.status = status; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    
    public List<StockTransactionItem> getTransactionItems() { return transactionItems; }
    public void setTransactionItems(List<StockTransactionItem> transactionItems) { this.transactionItems = transactionItems; }
    
    // Helper methods
    public void addTransactionItem(StockTransactionItem item) {
        transactionItems.add(item);
        item.setStockTransaction(this);
        recalculateTotal();
    }
    
    public void removeTransactionItem(StockTransactionItem item) {
        transactionItems.remove(item);
        item.setStockTransaction(null);
        recalculateTotal();
    }
    
    private void recalculateTotal() {
        this.totalAmount = transactionItems.stream()
            .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StockTransaction that = (StockTransaction) o;
        return Objects.equals(transactionId, that.transactionId) && 
               Objects.equals(transactionNumber, that.transactionNumber);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(transactionId, transactionNumber);
    }
    
    @Override
    public String toString() {
        return "StockTransaction{" +
                "transactionId=" + transactionId +
                ", transactionNumber='" + transactionNumber + '\'' +
                ", transactionType=" + transactionType +
                ", totalAmount=" + totalAmount +
                ", status=" + status +
                '}';
    }
}