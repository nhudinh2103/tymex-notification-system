package com.tymex.notification.channels;

import com.tymex.notification.common.model.Notification;
import com.tymex.notification.common.model.NotificationChannel;
import com.tymex.notification.common.model.User;
import com.tymex.notification.common.response.NotificationResponse;

/**
 * Interface for notification channel strategies.
 * Implements the Strategy Pattern for different notification delivery methods.
 */
public interface NotificationChannelStrategy {
    
    /**
     * Get the type of this notification channel.
     * 
     * @return The notification channel type
     */
    NotificationChannel getChannelType();
    
    /**
     * Notify a user through this channel.
     * 
     * @param user The user to notify
     * @param notification The notification content
     * @return The result of the notification operation
     */
    NotificationResponse notify(User user, Notification notification);
    
    /**
     * Validate that the user has the required data for this channel.
     * 
     * @param user The user to validate
     * @return true if the user has valid data for this channel, false otherwise
     */
    boolean validateUserData(User user);
}

