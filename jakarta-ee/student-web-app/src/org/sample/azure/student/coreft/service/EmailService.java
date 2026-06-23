package org.sample.azure.student.coreft.service;

/**
 * Contract for sending email notifications.
 * <p>
 * Decoupled from any specific email provider so that implementations
 * (e.g. Azure Communication Services) can be swapped or mocked in tests.
 */
public interface EmailService {

    /**
     * Send a welcome email to a newly registered student.
     *
     * @param to            the recipient email address
     * @param recipientName the student's display name used in the message body
     * @throws Exception if the email could not be sent
     */
    void sendWelcomeEmail(String to, String recipientName) throws Exception;
}
