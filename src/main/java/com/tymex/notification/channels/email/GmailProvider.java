package com.tymex.notification.channels.email;

import com.tymex.notification.common.response.ProviderResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Gmail email provider implementation.
 * Simulates sending emails via Gmail API.
 * 
 * Activated when: notification.email.provider=gmail
 */
@Component
@ConditionalOnProperty(name = "notification.email.provider", havingValue = "gmail")
public class GmailProvider implements EmailProvider {
    
    private final String apiKey;
    private final String fromAddress;
    
    public GmailProvider(
            @Value("${notification.email.api-key:your_gmail_api_key}") String apiKey,
            @Value("${notification.email.from-address:noreply@gmail.com}") String fromAddress) {
        this.apiKey = apiKey;
        this.fromAddress = fromAddress;
        // In real implementation:
        // Gmail gmail = new Gmail.Builder(transport, jsonFactory, credential).build();
    }
    
    @Override
    public ProviderResponse sendEmail(String to, String subject, String body) {
        // Simulate Gmail API call
        // In real implementation:
        // Message message = createEmail(to, fromAddress, subject, body);
        // gmail.users().messages().send("me", message).execute();
        
        System.out.printf("""
                    [Gmail API] Sending email...
                    [Gmail API] From: %s
                    [Gmail API] To: %s
                    [Gmail API] Subject: %s
                """, fromAddress, to, subject);
        
        String messageId = "gmail_" + System.currentTimeMillis();
        return ProviderResponse.success(messageId);
    }
    
    @Override
    public String getProviderName() {
        return "gmail";
    }
}

