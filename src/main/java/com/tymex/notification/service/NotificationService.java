package com.tymex.notification.service;

import com.tymex.notification.channels.NotificationChannelStrategy;
import com.tymex.notification.common.model.Notification;
import com.tymex.notification.common.model.NotificationChannel;
import com.tymex.notification.common.model.User;
import com.tymex.notification.common.response.NotificationResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class NotificationService {
    
    private final Map<NotificationChannel, NotificationChannelStrategy> channels;
    
    public NotificationService(List<NotificationChannelStrategy> channelStrategies) {
        this.channels = new EnumMap<>(NotificationChannel.class);
        
        // Register all available channel strategies
        for (NotificationChannelStrategy strategy : channelStrategies) {
            registerChannel(strategy);
        }
    }
    
    public void registerChannel(NotificationChannelStrategy channel) {
        channels.put(channel.getChannelType(), channel);
        System.out.println("Registered notification channel: " + channel.getChannelType().getValue());
    }
    
    public void unregisterChannel(NotificationChannel channelType) {
        if (channels.remove(channelType) != null) {
            System.out.println("Unregistered notification channel: " + channelType.getValue());
        }
    }
    
    public Set<NotificationChannel> getAvailableChannels() {
        return Collections.unmodifiableSet(channels.keySet());
    }
    
    private Set<NotificationChannel> getUserEnabledChannels(User user) {
        Set<NotificationChannel> enabledChannels = new HashSet<>();
        for (NotificationChannel channel : user.getEnabledChannels()) {
            if (channels.containsKey(channel)) {
                enabledChannels.add(channel);
            }
        }
        return enabledChannels;
    }
    
    /**
     * Notify a user through their preferred channels.
     *
     * @param user The user to notify
     * @param notification The notification to send
     * @return List of results from each channel used
     */
    public List<NotificationResponse> sendNotification(User user, Notification notification) {
        List<NotificationResponse> results = new ArrayList<>();
        
        // Use user's preferred channels
        Set<NotificationChannel> channelsToUse = getUserEnabledChannels(user);
        
        if (channelsToUse.isEmpty()) {
            results.add(NotificationResponse.failure("none", 
                    "No valid notification channels available for this user"));
            return results;
        }
        
        // Notify through each enabled channel
        for (NotificationChannel channelType : channelsToUse) {
            NotificationChannelStrategy channel = channels.get(channelType);
            
            NotificationResponse result = channel.notify(user, notification);
            results.add(result);
        }
        
        return results;
    }

}
