package com.pahanaedu.billing.dto;

import java.util.Map;

/**
 * DTO for notification requests
 */
public class NotificationRequest {
    
    public enum NotificationType {
        BILL_CREATED,
        LOW_STOCK_ALERT,
        SYSTEM_EVENT,
        USER_ACTION
    }
    
    public enum DeliveryMethod {
        EMAIL,
        SMS,
        BOTH
    }
    
    private NotificationType type;
    private DeliveryMethod deliveryMethod;
    private String recipient;
    private String subject;
    private String message;
    private Map<String, Object> templateData;
    
    // Constructors
    public NotificationRequest() {}
    
    public NotificationRequest(NotificationType type, DeliveryMethod deliveryMethod, 
                             String recipient, String subject, String message) {
        this.type = type;
        this.deliveryMethod = deliveryMethod;
        this.recipient = recipient;
        this.subject = subject;
        this.message = message;
    }
    
    // Getters and setters
    public NotificationType getType() { return type; }
    public void setType(NotificationType type) { this.type = type; }
    
    public DeliveryMethod getDeliveryMethod() { return deliveryMethod; }
    public void setDeliveryMethod(DeliveryMethod deliveryMethod) { this.deliveryMethod = deliveryMethod; }
    
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public Map<String, Object> getTemplateData() { return templateData; }
    public void setTemplateData(Map<String, Object> templateData) { this.templateData = templateData; }
}