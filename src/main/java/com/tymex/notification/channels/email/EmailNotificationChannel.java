package com.tymex.notification.channels.email;

import com.tymex.notification.channels.NotificationChannelStrategy;
import com.tymex.notification.common.model.Notification;
import com.tymex.notification.common.model.NotificationChannel;
import com.tymex.notification.common.model.User;
import com.tymex.notification.common.response.NotificationResponse;
import com.tymex.notification.common.response.ProviderResponse;
import org.springframework.stereotype.Component;

/**
 * Email notification channel implementation.
 * Delegates to email providers via dependency injection (Gmail, Outlook, Office365).
 */
@Component
public class EmailNotificationChannel implements NotificationChannelStrategy {
    
    private final EmailProvider emailProvider;
    
    public EmailNotificationChannel(EmailProvider emailProvider) {
        this.emailProvider = emailProvider;
    }
    
    @Override
    public NotificationChannel getChannelType() {
        return NotificationChannel.EMAIL;
    }
    
    @Override
    public NotificationResponse notify(User user, Notification notification) {
        if (!validateUserData(user)) {
            return NotificationResponse.failure("email", "User does not have a valid email address");
        }
        
        System.out.printf("""
                [EMAIL] Sending email to %s
                        Subject: %s
                        Message: %s
                        Provider: %s
                """, user.getEmail(), notification.subject(), notification.message(), emailProvider.getProviderName());
        
        // Delegate to the email provider
        ProviderResponse response = emailProvider.sendEmail(
                user.getEmail(),
                notification.subject(),
                notification.message()
        );
        
        if (response.success()) {
            return NotificationResponse.success(
                    "email",
                    user.getEmail(),
                    response.messageId(),
                    emailProvider.getProviderName()
            );
        } else {
            return NotificationResponse.failure("email", response.error());
        }
    }
    
    @Override
    public boolean validateUserData(User user) {
        return user.getEmail() != null && user.getEmail().contains("@");
    }
}

