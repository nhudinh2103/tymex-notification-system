package com.tymex.notification.channels.sms;

import com.tymex.notification.channels.NotificationChannelStrategy;
import com.tymex.notification.common.model.Notification;
import com.tymex.notification.common.model.NotificationChannel;
import com.tymex.notification.common.model.User;
import com.tymex.notification.common.response.NotificationResponse;
import com.tymex.notification.common.response.ProviderResponse;
import org.springframework.stereotype.Component;

/**
 * SMS notification channel implementation.
 * Delegates to SMS providers via dependency injection (MobiFone, Twilio, Nexmo).
 */
@Component
public class SmsNotificationChannel implements NotificationChannelStrategy {
    
    private static final int SMS_MAX_LENGTH = 160;
    
    private final SmsProvider smsProvider;
    
    public SmsNotificationChannel(SmsProvider smsProvider) {
        this.smsProvider = smsProvider;
    }
    
    @Override
    public NotificationChannel getChannelType() {
        return NotificationChannel.SMS;
    }
    
    @Override
    public NotificationResponse notify(User user, Notification notification) {
        if (!validateUserData(user)) {
            return NotificationResponse.failure("sms", "User does not have a valid phone number");
        }
        
        // Format SMS message (SMS typically has character limits)
        String smsMessage = notification.subject() + ": " + notification.message();
        if (smsMessage.length() > SMS_MAX_LENGTH) {
            smsMessage = smsMessage.substring(0, SMS_MAX_LENGTH - 3) + "...";
        }
        
        System.out.printf("""
                [SMS] Sending SMS to %s
                      Message: %s
                      Provider: %s
                """, user.getPhoneNumber(), smsMessage, smsProvider.getProviderName());
        
        // Delegate to the SMS provider
        ProviderResponse response = smsProvider.sendSms(user.getPhoneNumber(), smsMessage);
        
        if (response.success()) {
            return NotificationResponse.success(
                    "sms",
                    user.getPhoneNumber(),
                    response.messageId(),
                    smsProvider.getProviderName()
            );
        } else {
            return NotificationResponse.failure("sms", response.error());
        }
    }
    
    @Override
    public boolean validateUserData(User user) {
        return user.getPhoneNumber() != null && !user.getPhoneNumber().isBlank();
    }
}

