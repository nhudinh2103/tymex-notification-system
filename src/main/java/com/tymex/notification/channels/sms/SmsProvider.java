package com.tymex.notification.channels.sms;

import com.tymex.notification.common.response.ProviderResponse;

/**
 * Interface for SMS providers.
 * Allows different SMS service providers to be used interchangeably via dependency injection.
 */
public interface SmsProvider {
    
    /**
     * Send an SMS through this provider.
     *
     * @param phoneNumber Recipient phone number
     * @param message SMS message content
     * @return Response containing message ID and status
     */
    ProviderResponse sendSms(String phoneNumber, String message);
    
    /**
     * Get the name of this provider.
     *
     * @return Provider name (e.g., "mobifone", "viettel)
     */
    String getProviderName();
}

