package com.pahanaedu.billing.service;

import com.pahanaedu.billing.dto.CustomerReportDto;
import com.pahanaedu.billing.dto.InventoryReportDto;
import com.pahanaedu.billing.dto.SalesReportDto;
import com.pahanaedu.billing.entity.Customer;
import com.pahanaedu.billing.entity.Item;
import com.pahanaedu.billing.repository.BillRepository;
import com.pahanaedu.billing.repository.CustomerRepository;
import com.pahanaedu.billing.repository.ItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for generating business reports and analytics
 */
@Service
@Transactional(readOnly = true)
public class ReportService {
    
    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);
    
    private final BillRepository billRepository;
    private final CustomerRepository customerRepository;
    private final ItemRepository itemRepository;
    
    @Autowired
    public ReportService(BillRepository billRepository, 
                        CustomerRepository customerRepository,
                        ItemRepository itemRepository) {
        this.billRepository = billRepository;
        this.customerRepository = customerRepository;
        this.itemRepository = itemRepository;
    }
    
    /**
     * Generate daily sales report for a date range
     * @param startDate start date (inclusive)
     * @param endDate end date (inclusive)
     * @return list of daily sales data
     */
    public List<SalesReportDto> getDailySalesReport(LocalDate startDate, LocalDate endDate) {
        logger.info("Generating daily sales report from {} to {}", startDate, endDate);
        
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        List<Object[]> results = billRepository.getDailySalesReport(startDate, endDate);
        
        return results.stream()
                .map(result -> new SalesReportDto(
                    (LocalDate) result[0],
                    ((Number) result[1]).longValue(),
                    (BigDecimal) result[2]
                ))
                .collect(Collectors.toList());
    }
    
    /**
     * Generate monthly sales report for a specific year
     * @param year the year to generate report for
     * @return list of monthly sales data
     */
    public List<SalesReportDto> getMonthlySalesReport(int year) {
        logger.info("Generating monthly sales report for year {}", year);
        
        List<Object[]> results = billRepository.getMonthlySalesReport(year);
        
        return results.stream()
                .map(result -> {
                    int month = ((Number) result[0]).intValue();
                    LocalDate monthDate = YearMonth.of(year, month).atDay(1);
                    return new SalesReportDto(
                        monthDate,
                        ((Number) result[1]).longValue(),
                        (BigDecimal) result[2]
                    );
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Get total sales amount for a date range
     * @param startDate start date (inclusive)
     * @param endDate end date (inclusive)
     * @return total sales amount
     */
    public BigDecimal getTotalSalesAmount(LocalDate startDate, LocalDate endDate) {
        logger.info("Getting total sales amount from {} to {}", startDate, endDate);
        
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        
        BigDecimal totalSales = billRepository.getTotalSalesAmountByDateRange(startDate, endDate);
        return totalSales != null ? totalSales : BigDecimal.ZERO;
    }
    
    /**
     * Get top customers by billing amount
     * @param limit maximum number of customers to return (default 5)
     * @return list of top customers with their billing amounts
     */
    public List<CustomerReportDto> getTopCustomersByBillingAmount(int limit) {
        logger.info("Getting top {} customers by billing amount", limit);
        
        if (limit <= 0) {
            limit = 5; // Default to top 5
        }
        
        Pageable pageable = PageRequest.of(0, limit);
        List<Object[]> results = billRepository.getTopCustomersByBillingAmount(pageable);
        
        return results.stream()
                .map(result -> new CustomerReportDto(
                    (Customer) result[0],
                    (BigDecimal) result[1]
                ))
                .collect(Collectors.toList());
    }
    
    /**
     * Get top 5 customers by billing amount (convenience method)
     * @return list of top 5 customers with their billing amounts
     */
    public List<CustomerReportDto> getTopCustomers() {
        return getTopCustomersByBillingAmount(5);
    }
    
    /**
     * Generate comprehensive inventory report
     * @return inventory report with low stock and out of stock items
     */
    public InventoryReportDto getInventoryReport() {
        logger.info("Generating comprehensive inventory report");
        
        List<Item> lowStockItems = itemRepository.findLowStockItems();
        List<Item> outOfStockItems = itemRepository.findOutOfStockItems();
        Long totalItemCount = itemRepository.count();
        BigDecimal totalInventoryValue = itemRepository.getTotalInventoryValue();
        
        return new InventoryReportDto(lowStockItems, outOfStockItems, 
                                    totalItemCount, totalInventoryValue);
    }
    
    /**
     * Get low stock items requiring attention
     * @return list of items with low stock
     */
    public List<Item> getLowStockItems() {
        logger.info("Getting low stock items");
        return itemRepository.findLowStockItems();
    }
    
    /**
     * Get out of stock items
     * @return list of items that are out of stock
     */
    public List<Item> getOutOfStockItems() {
        logger.info("Getting out of stock items");
        return itemRepository.findOutOfStockItems();
    }
    
    /**
     * Get total inventory value
     * @return total value of all items in inventory
     */
    public BigDecimal getTotalInventoryValue() {
        logger.info("Calculating total inventory value");
        BigDecimal totalValue = itemRepository.getTotalInventoryValue();
        return totalValue != null ? totalValue : BigDecimal.ZERO;
    }
    
    /**
     * Get sales summary for today
     * @return sales report for current date
     */
    public SalesReportDto getTodaysSalesSummary() {
        logger.info("Getting today's sales summary");
        
        LocalDate today = LocalDate.now();
        List<SalesReportDto> todaysReport = getDailySalesReport(today, today);
        
        if (!todaysReport.isEmpty()) {
            return todaysReport.get(0);
        } else {
            return new SalesReportDto(today, 0L, BigDecimal.ZERO);
        }
    }
    
    /**
     * Get sales summary for current month
     * @return sales report for current month
     */
    public SalesReportDto getCurrentMonthSalesSummary() {
        logger.info("Getting current month sales summary");
        
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        LocalDate endOfMonth = now.withDayOfMonth(now.lengthOfMonth());
        
        BigDecimal totalAmount = getTotalSalesAmount(startOfMonth, endOfMonth);
        long billCount = billRepository.countByBillDateBetween(startOfMonth, endOfMonth);
        
        return new SalesReportDto(startOfMonth, billCount, totalAmount);
    }
    
    /**
     * Get customer analytics for a specific customer
     * @param customer the customer to analyze
     * @return customer report with billing analytics
     */
    public CustomerReportDto getCustomerAnalytics(Customer customer) {
        logger.info("Getting analytics for customer: {}", customer.getName());
        
        BigDecimal totalBillingAmount = billRepository.getTotalSalesAmountByCustomer(customer);
        long totalBillCount = billRepository.findByCustomer(customer).size();
        
        return new CustomerReportDto(customer, 
                                   totalBillingAmount != null ? totalBillingAmount : BigDecimal.ZERO,
                                   totalBillCount);
    }
    
    /**
     * Get sales report for a specific date range with filtering
     * @param startDate start date (inclusive)
     * @param endDate end date (inclusive)
     * @param includeToday whether to include today's data
     * @return comprehensive sales report
     */
    public List<SalesReportDto> getSalesReportWithFiltering(LocalDate startDate, LocalDate endDate, boolean includeToday) {
        logger.info("Getting filtered sales report from {} to {}, includeToday: {}", startDate, endDate, includeToday);
        
        if (!includeToday && endDate.equals(LocalDate.now())) {
            endDate = endDate.minusDays(1);
        }
        
        return getDailySalesReport(startDate, endDate);
    }
    
    /**
     * Get dashboard summary with key metrics
     * @return map containing key business metrics
     */
    public DashboardSummaryDto getDashboardSummary() {
        logger.info("Generating dashboard summary");
        
        // Today's sales
        SalesReportDto todaysSales = getTodaysSalesSummary();
        
        // Current month sales
        SalesReportDto monthSales = getCurrentMonthSalesSummary();
        
        // Inventory metrics
        long lowStockCount = itemRepository.countLowStockItems();
        long outOfStockCount = itemRepository.countOutOfStockItems();
        BigDecimal totalInventoryValue = getTotalInventoryValue();
        
        // Customer metrics
        long totalCustomers = customerRepository.count();
        List<CustomerReportDto> topCustomers = getTopCustomers();
        
        return new DashboardSummaryDto(
            todaysSales,
            monthSales,
            lowStockCount,
            outOfStockCount,
            totalInventoryValue,
            totalCustomers,
            topCustomers
        );
    }
    
    /**
     * DTO for dashboard summary data
     */
    public static class DashboardSummaryDto {
        private SalesReportDto todaysSales;
        private SalesReportDto monthSales;
        private Long lowStockCount;
        private Long outOfStockCount;
        private BigDecimal totalInventoryValue;
        private Long totalCustomers;
        private List<CustomerReportDto> topCustomers;
        
        public DashboardSummaryDto(SalesReportDto todaysSales, SalesReportDto monthSales,
                                  Long lowStockCount, Long outOfStockCount, BigDecimal totalInventoryValue,
                                  Long totalCustomers, List<CustomerReportDto> topCustomers) {
            this.todaysSales = todaysSales;
            this.monthSales = monthSales;
            this.lowStockCount = lowStockCount;
            this.outOfStockCount = outOfStockCount;
            this.totalInventoryValue = totalInventoryValue;
            this.totalCustomers = totalCustomers;
            this.topCustomers = topCustomers;
        }
        
        // Getters and setters
        public SalesReportDto getTodaysSales() { return todaysSales; }
        public void setTodaysSales(SalesReportDto todaysSales) { this.todaysSales = todaysSales; }
        
        public SalesReportDto getMonthSales() { return monthSales; }
        public void setMonthSales(SalesReportDto monthSales) { this.monthSales = monthSales; }
        
        public Long getLowStockCount() { return lowStockCount; }
        public void setLowStockCount(Long lowStockCount) { this.lowStockCount = lowStockCount; }
        
        public Long getOutOfStockCount() { return outOfStockCount; }
        public void setOutOfStockCount(Long outOfStockCount) { this.outOfStockCount = outOfStockCount; }
        
        public BigDecimal getTotalInventoryValue() { return totalInventoryValue; }
        public void setTotalInventoryValue(BigDecimal totalInventoryValue) { this.totalInventoryValue = totalInventoryValue; }
        
        public Long getTotalCustomers() { return totalCustomers; }
        public void setTotalCustomers(Long totalCustomers) { this.totalCustomers = totalCustomers; }
        
        public List<CustomerReportDto> getTopCustomers() { return topCustomers; }
        public void setTopCustomers(List<CustomerReportDto> topCustomers) { this.topCustomers = topCustomers; }
    }
}