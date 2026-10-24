package com.learningapp.service;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Delivers the password reset link to the user.
 *
 * <p>When an SMTP host is configured the link is emailed. Otherwise, and whenever
 * {@code app.password-reset.dev-mode} is enabled, the link is written to the application log so
 * that local development and deployments without a mail server remain fully functional.
 */
@Component
public class PasswordResetNotifier {

    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetNotifier.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final String mailFrom;
    private final boolean mailConfigured;

    public PasswordResetNotifier(
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${app.password-reset.mail-from:no-reply@example.com}") String mailFrom,
            @Value("${spring.mail.host:}") String mailHost) {
        this.mailSenderProvider = mailSenderProvider;
        this.mailFrom = mailFrom;
        this.mailConfigured = StringUtils.hasText(mailHost);
    }

    /**
     * Send the password reset link to {@code toEmail}.
     *
     * @return true when delivery was attempted (either by an SMTP transport or by logging).
     */
    public boolean sendPasswordResetLink(String toEmail, String userName, String resetLink, boolean devMode) {
        if (devMode) {
            LOGGER.info("DEV MODE - password reset requested for '{}' (user '{}'). Reset link: {}",
                    toEmail, userName == null ? "" : userName, resetLink);
            return true;
        }

        JavaMailSender mailSender = mailConfigured ? mailSenderProvider.getIfAvailable() : null;
        if (mailSender == null) {
            LOGGER.warn("No SMTP host is configured, so the password reset email could not be sent to '{}'. "
                    + "Reset link: {}", toEmail, resetLink);
            return false;
        }

        if (!StringUtils.hasText(toEmail)) {
            return false;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(mailFrom);
            helper.setTo(toEmail);
            helper.setSubject("Reset your Learning App password");
            helper.setText(buildBody(userName, resetLink), true);
            mailSender.send(message);
            LOGGER.info("Password reset link sent to '{}'.", toEmail);
            return true;
        } catch (Exception exception) {
            LOGGER.error("Could not send the password reset email to '{}': {}", toEmail, exception.getMessage());
            return false;
        }
    }

    private String buildBody(String userName, String resetLink) {
        String greeting = StringUtils.hasText(userName) ? "Hello " + userName + "," : "Hello,";
        return greeting
                + "<p>We received a request to reset the password for your Learning App account.</p>"
                + "<p>Use the link below to choose a new password. It expires shortly and can only be used once.</p>"
                + "<p><a href=\"" + resetLink + "\">Reset my password</a></p>"
                + "<p>If you did not request this, you can safely ignore this message.</p>"
                + "<p>Darul Ilm &mdash; Learning App</p>";
    }
}
