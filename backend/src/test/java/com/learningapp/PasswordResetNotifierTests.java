package com.learningapp;

import com.learningapp.service.PasswordResetNotifier;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Phase 4 - Testing, item 1: the password reset notifier.
 *
 * <p>The notifier has three delivery paths and each of them had branches no test reached: the
 * dev mode log, the fallback log when no SMTP host is configured, and the SMTP send itself
 * including its failure handling. These tests drive all three.
 */
class PasswordResetNotifierTests {

    /**
     * A provider that hands out the given sender, or nothing when it is {@code null}.
     */
    private ObjectProvider<JavaMailSender> providerOf(JavaMailSender sender) {
        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        if (sender == null) {
            when(provider.getIfAvailable()).thenReturn(null);
        } else {
            when(provider.getIfAvailable()).thenReturn(sender);
        }
        return provider;
    }

    private JavaMailSender workingSender() throws Exception {
        JavaMailSender sender = mock(JavaMailSender.class);
        MimeMessage message = new MimeMessage((jakarta.mail.Session) null);
        when(sender.createMimeMessage()).thenReturn(message);
        return sender;
    }

    /**
     * Reads the body of a message that was built by the notifier. The notifier sends a multipart
     * message, and the helper wraps the HTML body in an alternative part, so the parts are read
     * recursively until the text is reached.
     */
    private String bodyOf(MimeMessage message) throws Exception {
        message.saveChanges();
        return readBody(message.getContent());
    }

    private String readBody(Object content) throws Exception {
        if (content instanceof jakarta.mail.internet.MimeMultipart multipart) {
            StringBuilder text = new StringBuilder();
            for (int index = 0; index < multipart.getCount(); index++) {
                text.append(readBody(multipart.getBodyPart(index).getContent()));
            }
            return text.toString();
        }
        return content == null ? "" : String.valueOf(content);
    }

    /**
     * In dev mode the link is written to the log and no message is built at all, so no mail
     * sender is needed.
     */
    @Test
    void devModeReportsSuccessWithoutTouchingTheMailSender() {
        PasswordResetNotifier notifier = new PasswordResetNotifier(providerOf(null), "no-reply@example.com", "");

        assertTrue(notifier.sendPasswordResetLink("user@example.com", "user", "http://example.com/reset", true));
    }

    /**
     * Without a configured SMTP host the link is written to the log instead, and the notifier
     * reports that it could not deliver the message.
     */
    @Test
    void withoutAnSmtpHostTheLinkIsLoggedAndTheDeliveryIsReportedAsFailed() {
        PasswordResetNotifier notifier = new PasswordResetNotifier(providerOf(null), "no-reply@example.com", "");

        assertFalse(notifier.sendPasswordResetLink("user@example.com", "user", "http://example.com/reset", false));
    }

    /**
     * When the host is configured but no sender is on the classpath, the notifier falls back to
     * logging rather than failing with a null pointer.
     */
    @Test
    void aConfiguredHostWithoutASenderFallsBackToTheLog() {
        PasswordResetNotifier notifier = new PasswordResetNotifier(providerOf(null), "no-reply@example.com", "smtp.example.com");

        assertFalse(notifier.sendPasswordResetLink("user@example.com", "user", "http://example.com/reset", false));
    }

    /**
     * The message that goes out carries the reset link and names the user.
     */
    @Test
    void theMessageCarriesTheResetLinkAndTheUserName() throws Exception {
        JavaMailSender sender = workingSender();
        PasswordResetNotifier notifier = new PasswordResetNotifier(providerOf(sender), "no-reply@example.com", "smtp.example.com");

        assertTrue(notifier.sendPasswordResetLink("user@example.com", "A Learner", "http://example.com/reset", false));

        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(sender).send(captor.capture());
        MimeMessage message = captor.getValue();

        assertEquals("Reset your Learning App password", message.getSubject());
        assertEquals("no-reply@example.com", message.getFrom()[0].toString());
        assertEquals("user@example.com", message.getAllRecipients()[0].toString());

        String body = bodyOf(message);
        assertTrue(body.contains("http://example.com/reset"), "The body must carry the reset link.");
        assertTrue(body.contains("A Learner"), "The body must name the user.");
    }

    /**
     * A message sent to a user whose name is missing still greets them, without a stray space.
     */
    @Test
    void aMessageWithoutAUserNameStillGreetsTheReader() throws Exception {
        JavaMailSender sender = workingSender();
        PasswordResetNotifier notifier = new PasswordResetNotifier(providerOf(sender), "no-reply@example.com", "smtp.example.com");

        assertTrue(notifier.sendPasswordResetLink("user@example.com", null, "http://example.com/reset", false));

        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(sender).send(captor.capture());

        String body = bodyOf(captor.getValue());
        assertTrue(body.contains("Hello,"), "The greeting must not be empty.");
    }

    /**
     * A blank recipient is rejected before the message is built, so nothing is sent to nobody.
     */
    @Test
    void aBlankRecipientIsNotSentTo() throws Exception {
        JavaMailSender sender = workingSender();
        PasswordResetNotifier notifier = new PasswordResetNotifier(providerOf(sender), "no-reply@example.com", "smtp.example.com");

        assertFalse(notifier.sendPasswordResetLink("   ", "user", "http://example.com/reset", false));

        verify(sender, never()).send(any(MimeMessage.class));
    }

    /**
     * A transport failure is caught and reported as a failed delivery rather than being allowed
     * to escape as an exception, so a broken mail server cannot fail the password reset request.
     */
    @Test
    void aTransportFailureIsReportedAsAFailedDelivery() throws Exception {
        JavaMailSender sender = workingSender();
        doThrow(new MailSendException("the mail server is down"))
                .when(sender).send(any(MimeMessage.class));
        PasswordResetNotifier notifier = new PasswordResetNotifier(providerOf(sender), "no-reply@example.com", "smtp.example.com");

        assertFalse(notifier.sendPasswordResetLink("user@example.com", "user", "http://example.com/reset", false));
    }

    /**
     * A failure while the message is being built is caught in the same way as a transport
     * failure.
     */
    @Test
    void aFailureWhileBuildingTheMessageIsReportedAsAFailedDelivery() {
        JavaMailSender sender = mock(JavaMailSender.class);
        when(sender.createMimeMessage()).thenThrow(new IllegalStateException("no session"));
        PasswordResetNotifier notifier = new PasswordResetNotifier(providerOf(sender), "no-reply@example.com", "smtp.example.com");

        assertFalse(notifier.sendPasswordResetLink("user@example.com", "user", "http://example.com/reset", false));
    }

    /**
     * The message is sent as HTML, so the reset link is a link rather than plain text.
     */
    @Test
    void theMessageIsSentAsHtml() throws Exception {
        JavaMailSender sender = workingSender();
        PasswordResetNotifier notifier = new PasswordResetNotifier(providerOf(sender), "no-reply@example.com", "smtp.example.com");

        assertTrue(notifier.sendPasswordResetLink("user@example.com", "A Learner", "http://example.com/reset", false));

        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(sender).send(captor.capture());

        MimeMessage message = captor.getValue();
        assertNotNull(message.getContent());
        String body = bodyOf(message);
        assertTrue(body.contains("<a href="), "The reset link must be an HTML link.");
    }

    /**
     * The helper that builds the body is exercised through the message it produces, so the
     * wording of the email is covered together with the sending of it.
     */
    @Test
    void theBodyExplainsWhatTheLinkDoes() throws Exception {
        JavaMailSender sender = workingSender();
        PasswordResetNotifier notifier = new PasswordResetNotifier(providerOf(sender), "no-reply@example.com", "smtp.example.com");

        assertTrue(notifier.sendPasswordResetLink("user@example.com", "A Learner", "http://example.com/reset", false));

        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(sender).send(captor.capture());

        String body = bodyOf(captor.getValue());
        assertTrue(body.contains("expires shortly"), "The body must say the link expires.");
        assertTrue(body.contains("only be used once"), "The body must say the link is single use.");
    }
}
