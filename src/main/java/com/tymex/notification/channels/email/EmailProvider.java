package com.tymex.notification.channels.email;

import com.tymex.notification.common.response.ProviderResponse;

/**
 * Interface for email providers.
 * Allows different email service providers to be used interchangeably via dependency injection.
 */
public interface EmailProvider {
    
    /**
     * Send an email through this provider.
     *
     * @param to Recipient email address
     * @param subject Email subject
     * @param body Email body content
     * @return Response containing message ID and status
     */
    ProviderResponse sendEmail(String to, String subject, String body);
    
    /**
     * Get the name of this provider.
     *
     * @return Provider name (e.g., "gmail", "outlook")
     */
    String getProviderName();
}

