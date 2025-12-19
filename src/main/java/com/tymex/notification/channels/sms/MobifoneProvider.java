package com.tymex.notification.channels.sms;

import com.tymex.notification.common.response.ProviderResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * MobiFone SMS provider implementation.
 * Simulates sending SMS via MobiFone API.
 * 
 * Activated when: notification.sms.provider=mobifone
 */
@Component
@ConditionalOnProperty(name = "notification.sms.provider", havingValue = "mobifone")
public class MobifoneProvider implements SmsProvider {
    
    private final String apiKey;
    private final String senderId;
    
    public MobifoneProvider(
            @Value("${notification.sms.api-key:your_mobifone_api_key}") String apiKey,
            @Value("${notification.sms.sender-id:NOTIFY}") String senderId) {
        this.apiKey = apiKey;
        this.senderId = senderId;
        // In real implementation:
        // MobifoneClient client = new MobifoneClient(apiKey);
    }
    
    @Override
    public ProviderResponse sendSms(String phoneNumber, String message) {
        // Simulate MobiFone API call
        // In real implementation:
        // MobifoneResponse response = client.sendSms(senderId, phoneNumber, message);
        
        System.out.printf("""
                    [MobiFone API] Sending SMS...
                    [MobiFone API] From: %s
                    [MobiFone API] To: %s
                    [MobiFone API] Message: %s
                """, senderId, phoneNumber, message);
        
        String messageId = "mobifone_" + System.currentTimeMillis();
        return ProviderResponse.success(messageId);
    }
    
    @Override
    public String getProviderName() {
        return "mobifone";
    }
}

