package com.tymex.notification.common.model;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class User {
    
    private final String id;
    private final String name;
    private final String email;
    private final String phoneNumber;
    private final Set<NotificationChannel> enabledChannels;
    
    public User(String id, String name, String email, String phoneNumber) {
        this(id, name, email, phoneNumber, Set.of());
    }
    
    public User(String id, String name, String email, String phoneNumber, Collection<NotificationChannel> enabledChannels) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        if (enabledChannels != null) {
            // We don't care order in enabled channels, so use HashSet to remove duplicates
            this.enabledChannels = new HashSet<>(enabledChannels);
        } else {
            this.enabledChannels = new HashSet<>();
        }
    }
    
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public Set<NotificationChannel> getEnabledChannels() {
        return new HashSet<>(enabledChannels);
    }
    
    public boolean hasChannelEnabled(NotificationChannel channel) {
        return enabledChannels.contains(channel);
    }
    
    public void enableChannel(NotificationChannel channel) {
        if (!enabledChannels.contains(channel)) {
            enabledChannels.add(channel);
        }
    }
    
    public void disableChannel(NotificationChannel channel) {
        enabledChannels.remove(channel);
    }
    
    @Override
    public String toString() {
        return "User{id='%s', name='%s', email='%s', phoneNumber='%s', enabledChannels=%s}"
                .formatted(id, name, email, phoneNumber, enabledChannels);
    }
}

