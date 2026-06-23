package org.sample.azure.student.coreft.service;

import com.azure.communication.email.EmailClient;
import com.azure.communication.email.models.EmailMessage;
import com.azure.communication.email.models.EmailSendResult;
import com.azure.communication.email.models.EmailSendStatus;
import com.azure.core.util.polling.PollResponse;
import com.azure.core.util.polling.SyncPoller;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AcsEmailService}.
 * <p>
 * The Azure Communication Services {@link EmailClient} is mocked so no network
 * calls are made.
 */
public class AcsEmailServiceTest {

    private static final String SENDER = "DoNotReply@test.azurecomm.net";
    private static final String RECIPIENT = "student@example.com";
    private static final String RECIPIENT_NAME = "Alice";

    private EmailClient mockEmailClient;
    private AcsEmailService emailService;

    @Before
    public void setUp() {
        mockEmailClient = Mockito.mock(EmailClient.class);
        emailService = new AcsEmailService(mockEmailClient, SENDER);
    }

    @Test
    public void sendWelcomeEmail_succeeds_whenAcsReturnsSucceeded() throws Exception {
        // Arrange
        EmailSendResult successResult = mockEmailSendResult(EmailSendStatus.SUCCEEDED, "op-123");
        @SuppressWarnings("unchecked")
        SyncPoller<EmailSendResult, EmailSendResult> poller =
                (SyncPoller<EmailSendResult, EmailSendResult>) Mockito.mock(SyncPoller.class);
        @SuppressWarnings("unchecked")
        PollResponse<EmailSendResult> pollResponse =
                (PollResponse<EmailSendResult>) Mockito.mock(PollResponse.class);

        when(mockEmailClient.beginSend(any(EmailMessage.class))).thenReturn(poller);
        when(poller.waitForCompletion()).thenReturn(pollResponse);
        when(pollResponse.getValue()).thenReturn(successResult);

        // Act
        emailService.sendWelcomeEmail(RECIPIENT, RECIPIENT_NAME);

        // Assert — client was called exactly once
        verify(mockEmailClient, times(1)).beginSend(any(EmailMessage.class));
    }

    @Test
    public void sendWelcomeEmail_capturesCorrectSubjectAndRecipient() throws Exception {
        // Arrange
        EmailSendResult successResult = mockEmailSendResult(EmailSendStatus.SUCCEEDED, "op-456");
        @SuppressWarnings("unchecked")
        SyncPoller<EmailSendResult, EmailSendResult> poller =
                (SyncPoller<EmailSendResult, EmailSendResult>) Mockito.mock(SyncPoller.class);
        @SuppressWarnings("unchecked")
        PollResponse<EmailSendResult> pollResponse =
                (PollResponse<EmailSendResult>) Mockito.mock(PollResponse.class);

        ArgumentCaptor<EmailMessage> messageCaptor = ArgumentCaptor.forClass(EmailMessage.class);

        when(mockEmailClient.beginSend(messageCaptor.capture())).thenReturn(poller);
        when(poller.waitForCompletion()).thenReturn(pollResponse);
        when(pollResponse.getValue()).thenReturn(successResult);

        // Act
        emailService.sendWelcomeEmail(RECIPIENT, RECIPIENT_NAME);

        // Assert message contents
        EmailMessage captured = messageCaptor.getValue();
        assertEquals("Sender address must match", SENDER, captured.getSenderAddress());
        assertNotNull("Subject must not be null", captured.getSubject());
        assertTrue("Subject must contain recipient name",
                captured.getSubject().contains(RECIPIENT_NAME));
        assertNotNull("Body must not be null", captured.getBodyPlainText());
        assertTrue("Body must contain recipient name",
                captured.getBodyPlainText().contains(RECIPIENT_NAME));
    }

    @Test(expected = RuntimeException.class)
    public void sendWelcomeEmail_throwsException_whenAcsReturnsFailed() throws Exception {
        // Arrange
        EmailSendResult failedResult = mockEmailSendResult(EmailSendStatus.FAILED, "op-fail");
        @SuppressWarnings("unchecked")
        SyncPoller<EmailSendResult, EmailSendResult> poller =
                (SyncPoller<EmailSendResult, EmailSendResult>) Mockito.mock(SyncPoller.class);
        @SuppressWarnings("unchecked")
        PollResponse<EmailSendResult> pollResponse =
                (PollResponse<EmailSendResult>) Mockito.mock(PollResponse.class);

        when(mockEmailClient.beginSend(any(EmailMessage.class))).thenReturn(poller);
        when(poller.waitForCompletion()).thenReturn(pollResponse);
        when(pollResponse.getValue()).thenReturn(failedResult);

        // Act — expected to throw
        emailService.sendWelcomeEmail(RECIPIENT, RECIPIENT_NAME);
    }

    @Test(expected = Exception.class)
    public void sendWelcomeEmail_propagatesException_whenClientThrows() throws Exception {
        // Arrange
        when(mockEmailClient.beginSend(any(EmailMessage.class)))
                .thenThrow(new RuntimeException("ACS connection error"));

        // Act — expected to propagate
        emailService.sendWelcomeEmail(RECIPIENT, RECIPIENT_NAME);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static EmailSendResult mockEmailSendResult(EmailSendStatus status, String id) {
        EmailSendResult result = Mockito.mock(EmailSendResult.class);
        when(result.getStatus()).thenReturn(status);
        when(result.getId()).thenReturn(id);
        return result;
    }
}
