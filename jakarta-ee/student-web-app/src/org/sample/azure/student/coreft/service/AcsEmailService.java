package org.sample.azure.student.coreft.service;

import com.azure.communication.email.EmailClient;
import com.azure.communication.email.EmailClientBuilder;
import com.azure.communication.email.models.EmailAddress;
import com.azure.communication.email.models.EmailMessage;
import com.azure.communication.email.models.EmailSendResult;
import com.azure.communication.email.models.EmailSendStatus;
import com.azure.core.util.polling.PollResponse;
import com.azure.core.util.polling.SyncPoller;
import com.azure.identity.DefaultAzureCredentialBuilder;
import org.apache.log4j.Logger;

/**
 * Azure Communication Services implementation of {@link EmailService}.
 *
 * <p>Configuration is read from environment variables at construction time:
 * <ul>
 *   <li>{@code ACS_ENDPOINT} — ACS endpoint URL; when present, Managed Identity
 *       ({@link com.azure.identity.DefaultAzureCredential}) is used for authentication.</li>
 *   <li>{@code ACS_CONNECTION_STRING} — ACS connection string; takes precedence when both are set.</li>
 *   <li>{@code ACS_SENDER_ADDRESS} — Verified sender address, e.g.
 *       {@code DoNotReply@xxxxxxxx.azurecomm.net}.</li>
 * </ul>
 *
 * <p>Managed Identity is the preferred authentication method for production deployments.
 * Set {@code ACS_ENDPOINT} (and ensure the identity has the
 * <em>Communication Services Contributor</em> or <em>Email Communication Data Sender</em> role)
 * and leave {@code ACS_CONNECTION_STRING} unset.
 */
public class AcsEmailService implements EmailService {

    private static final Logger logger = Logger.getLogger(AcsEmailService.class);

    private final EmailClient emailClient;
    private final String senderAddress;

    /**
     * Production constructor — reads configuration from environment variables.
     *
     * @throws IllegalStateException if neither {@code ACS_CONNECTION_STRING} nor
     *                               {@code ACS_ENDPOINT} is configured.
     */
    public AcsEmailService() {
        String connectionString = System.getenv("ACS_CONNECTION_STRING");
        String endpoint = System.getenv("ACS_ENDPOINT");
        this.senderAddress = System.getenv("ACS_SENDER_ADDRESS");

        if (senderAddress == null || senderAddress.isEmpty()) {
            logger.warn("ACS_SENDER_ADDRESS is not set; emails may be rejected by the ACS service.");
        }

        EmailClientBuilder builder = new EmailClientBuilder();
        if (connectionString != null && !connectionString.isEmpty()) {
            logger.info("AcsEmailService: using connection-string authentication.");
            builder.connectionString(connectionString);
        } else if (endpoint != null && !endpoint.isEmpty()) {
            logger.info("AcsEmailService: using Managed Identity (DefaultAzureCredential) against endpoint " + endpoint);
            builder.endpoint(endpoint)
                   .credential(new DefaultAzureCredentialBuilder().build());
        } else {
            throw new IllegalStateException(
                "Azure Communication Services email is not configured. "
                + "Set either ACS_CONNECTION_STRING or ACS_ENDPOINT environment variable.");
        }
        this.emailClient = builder.buildClient();
    }

    /**
     * Package-private constructor for unit testing — accepts a pre-built (mocked) client.
     *
     * @param emailClient   a mock or test-double {@link EmailClient}
     * @param senderAddress the sender address to use in messages
     */
    AcsEmailService(EmailClient emailClient, String senderAddress) {
        this.emailClient = emailClient;
        this.senderAddress = senderAddress;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Sends a welcome email using the Azure Communication Services Email SDK.
     * The call blocks until the ACS service confirms delivery or reports a failure.
     */
    @Override
    public void sendWelcomeEmail(String to, String recipientName) throws Exception {
        logger.info("Preparing ACS welcome email to: " + to);

        EmailMessage message = new EmailMessage()
                .setSenderAddress(senderAddress)
                .setToRecipients(new EmailAddress(to))
                .setSubject("Welcome, " + recipientName + "!")
                .setBodyPlainText(
                        "Dear " + recipientName + ",\n\n"
                        + "Your student profile has been created successfully.\n\n"
                        + "Regards,\nAdmin");

        SyncPoller<EmailSendResult, EmailSendResult> poller = emailClient.beginSend(message);
        PollResponse<EmailSendResult> response = poller.waitForCompletion();

        EmailSendResult result = response.getValue();
        if (result != null && EmailSendStatus.SUCCEEDED.equals(result.getStatus())) {
            logger.info("ACS email sent successfully to: " + to + " (operationId=" + result.getId() + ")");
        } else {
            String status = (result != null) ? String.valueOf(result.getStatus()) : "null";
            logger.warn("ACS email send finished with non-success status=" + status + " to: " + to);
            throw new RuntimeException("Email sending did not succeed; ACS status=" + status);
        }
    }
}
