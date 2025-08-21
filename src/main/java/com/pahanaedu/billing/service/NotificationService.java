package com.pahanaedu.billing.service;

import com.pahanaedu.billing.config.NotificationConfig;
import com.pahanaedu.billing.dto.NotificationRequest;
import com.pahanaedu.billing.entity.Bill;
import com.pahanaedu.billing.entity.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Service for handling notifications (email/SMS)
 */
@Service
public class NotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Autowired
    private NotificationConfig notificationConfig;
    
    /**
     * Send notification asynchronously
     */
    @Async
    public CompletableFuture<Boolean> sendNotification(NotificationRequest request) {
        try {
            if (!notificationConfig.isEnabled()) {
                logger.info("Notifications are disabled globally");
                return CompletableFuture.completedFuture(false);
            }
            
            boolean emailSent = false;
            boolean smsSent = false;
            
            switch (request.getDeliveryMethod()) {
                case EMAIL:
                    emailSent = sendEmail(request);
                    break;
                case SMS:
                    smsSent = sendSms(request);
                    break;
                case BOTH:
                    emailSent = sendEmail(request);
                    smsSent = sendSms(request);
                    break;
            }
            
            return CompletableFuture.completedFuture(emailSent || smsSent);
            
        } catch (Exception e) {
            logger.error("Failed to send notification: {}", e.getMessage(), e);
            return CompletableFuture.completedFuture(false);
        }
    }
    
    /**
     * Send bill creation notification
     */
    public void notifyBillCreated(Bill bill, String recipientEmail) {
        if (bill == null || recipientEmail == null) {
            return;
        }
        
        String subject = "New Bill Created - " + bill.getBillNumber();
        String message = buildBillCreatedMessage(bill);
        
        NotificationRequest request = new NotificationRequest(
            NotificationRequest.NotificationType.BILL_CREATED,
            NotificationRequest.DeliveryMethod.EMAIL,
            recipientEmail,
            subject,
            message
        );
        
        sendNotification(request);
        logger.info("Bill creation notification sent for bill: {}", bill.getBillNumber());
    }
    
    /**
     * Send low stock alert notification
     */
    public void notifyLowStock(List<Item> lowStockItems, String recipientEmail) {
        if (lowStockItems == null || lowStockItems.isEmpty() || recipientEmail == null) {
            return;
        }
        
        String subject = "Low Stock Alert - " + lowStockItems.size() + " items";
        String message = buildLowStockMessage(lowStockItems);
        
        NotificationRequest request = new NotificationRequest(
            NotificationRequest.NotificationType.LOW_STOCK_ALERT,
            NotificationRequest.DeliveryMethod.EMAIL,
            recipientEmail,
            subject,
            message
        );
        
        sendNotification(request);
        logger.info("Low stock notification sent for {} items", lowStockItems.size());
    }
    
    /**
     * Send system event notification
     */
    public void notifySystemEvent(String eventType, String eventDetails, String recipientEmail) {
        if (eventType == null || recipientEmail == null) {
            return;
        }
        
        String subject = "System Event: " + eventType;
        String message = "System Event Details:\n\n" + 
                        "Event Type: " + eventType + "\n" +
                        "Details: " + (eventDetails != null ? eventDetails : "No additional details") + "\n" +
                        "Timestamp: " + java.time.LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        
        NotificationRequest request = new NotificationRequest(
            NotificationRequest.NotificationType.SYSTEM_EVENT,
            NotificationRequest.DeliveryMethod.EMAIL,
            recipientEmail,
            subject,
            message
        );
        
        sendNotification(request);
        logger.info("System event notification sent: {}", eventType);
    }
    
    /**
     * Send email notification
     */
    private boolean sendEmail(NotificationRequest request) {
        try {
            if (!notificationConfig.getEmail().isEnabled()) {
                logger.info("Email notifications are disabled");
                return false;
            }
            
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(notificationConfig.getEmail().getFrom());
            message.setTo(request.getRecipient());
            message.setSubject(request.getSubject());
            message.setText(request.getMessage());
            
            mailSender.send(message);
            logger.info("Email sent successfully to: {}", request.getRecipient());
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to send email to {}: {}", request.getRecipient(), e.getMessage());
            return false;
        }
    }
    
    /**
     * Send SMS notification (placeholder implementation)
     */
    private boolean sendSms(NotificationRequest request) {
        try {
            if (!notificationConfig.getSms().isEnabled()) {
                logger.info("SMS notifications are disabled");
                return false;
            }
            
            // Placeholder for SMS implementation
            // In a real implementation, you would integrate with Twilio or another SMS provider
            logger.info("SMS would be sent to: {} with message: {}", 
                       request.getRecipient(), request.getMessage());
            
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to send SMS to {}: {}", request.getRecipient(), e.getMessage());
            return false;
        }
    }
    
    /**
     * Build bill creation message
     */
    private String buildBillCreatedMessage(Bill bill) {
        StringBuilder message = new StringBuilder();
        message.append("A new bill has been created:\n\n");
        message.append("Bill Number: ").append(bill.getBillNumber()).append("\n");
        message.append("Customer: ").append(bill.getCustomer().getName()).append("\n");
        message.append("Account Number: ").append(bill.getCustomer().getAccountNumber()).append("\n");
        message.append("Bill Date: ").append(bill.getBillDate().format(DateTimeFormatter.ISO_LOCAL_DATE)).append("\n");
        message.append("Total Amount: $").append(bill.getTotalAmount()).append("\n");
        message.append("Status: ").append(bill.getStatus()).append("\n\n");
        message.append("Please review the bill in the system for complete details.");
        
        return message.toString();
    }
    
    /**
     * Build low stock message
     */
    private String buildLowStockMessage(List<Item> lowStockItems) {
        StringBuilder message = new StringBuilder();
        message.append("Low Stock Alert!\n\n");
        message.append("The following items are running low on stock:\n\n");
        
        for (Item item : lowStockItems) {
            message.append("- ").append(item.getName())
                   .append(" (Current Stock: ").append(item.getStockQuantity())
                   .append(", Price: $").append(item.getPrice()).append(")\n");
        }
        
        message.append("\nPlease restock these items to avoid billing issues.");
        
        return message.toString();
    }
}