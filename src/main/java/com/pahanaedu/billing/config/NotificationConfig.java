package com.pahanaedu.billing.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for notification system
 */
@Configuration
@ConfigurationProperties(prefix = "notification")
public class NotificationConfig {
    
    private Email email = new Email();
    private Sms sms = new Sms();
    private boolean enabled = true;
    
    public static class Email {
        private boolean enabled = true;
        private String from = "noreply@pahanaedu.com";
        private String subject = "Pahana Edu Billing System Notification";
        
        // Getters and setters
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        
        public String getFrom() { return from; }
        public void setFrom(String from) { this.from = from; }
        
        public String getSubject() { return subject; }
        public void setSubject(String subject) { this.subject = subject; }
    }
    
    public static class Sms {
        private boolean enabled = false;
        private String provider = "twilio";
        private String accountSid;
        private String authToken;
        private String fromNumber;
        
        // Getters and setters
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        
        public String getProvider() { return provider; }
        public void setProvider(String provider) { this.provider = provider; }
        
        public String getAccountSid() { return accountSid; }
        public void setAccountSid(String accountSid) { this.accountSid = accountSid; }
        
        public String getAuthToken() { return authToken; }
        public void setAuthToken(String authToken) { this.authToken = authToken; }
        
        public String getFromNumber() { return fromNumber; }
        public void setFromNumber(String fromNumber) { this.fromNumber = fromNumber; }
    }
    
    // Main getters and setters
    public Email getEmail() { return email; }
    public void setEmail(Email email) { this.email = email; }
    
    public Sms getSms() { return sms; }
    public void setSms(Sms sms) { this.sms = sms; }
    
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}