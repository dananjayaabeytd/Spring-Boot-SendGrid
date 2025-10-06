package com.mailsend.mail_send.email;

import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;

/**
 * Email service using SendGrid's HTTP API (not SMTP)
 * Includes retry logic and proper error handling
 */
@Service
@Slf4j
public class SendGridEmailService {

    private final SendGrid sendGrid;
    private final boolean emailEnabled;
    private final String fromEmail;
    private final String replyToEmail;

    public SendGridEmailService(
            @Value("${sendgrid.apiKey}") String apiKey,
            @Value("${email.enabled}") boolean emailEnabled,
            @Value("${email.from}") String fromEmail,
            @Value("${email.replyTo}") String replyToEmail) {

        this.sendGrid = new SendGrid(apiKey);
        this.emailEnabled = emailEnabled;
        this.fromEmail = fromEmail;
        this.replyToEmail = replyToEmail;

        log.info("SendGridEmailService initialized - emailEnabled: {}, fromEmail: {}",
                emailEnabled, fromEmail);
    }

    /**
     * Sends an email using SendGrid's HTTP API with retry logic
     */
    public Map<String, Object> sendEmail(String to, String subject, String htmlContent) {
        if (!emailEnabled) {
            log.info("Email sending disabled, returning email-disabled status");
            return Map.of("ok", true, "status", "email-disabled");
        }

        // Retry logic - 2 attempts with small backoff
        Exception lastException = null;
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                Response response = sendEmailAttempt(to, subject, htmlContent);

                // SendGrid returns 202 for successful queuing
                if (response.getStatusCode() == 202) {
                    log.info("Email sent successfully to {} (attempt {}): status={}",
                            to, attempt, response.getStatusCode());
                    return Map.of("ok", true, "status", response.getStatusCode());
                } else {
                    log.warn("Unexpected response from SendGrid (attempt {}): status={}, body={}",
                            attempt, response.getStatusCode(), response.getBody());
                    return Map.of("ok", false, "status", response.getStatusCode(),
                            "error", "Unexpected response from SendGrid");
                }

            } catch (IOException e) {
                lastException = e;
                log.warn("Email send attempt {} failed for {}: {}", attempt, to, e.getMessage());

                if (attempt < 2) {
                    // Small backoff before retry
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        // All attempts failed
        log.error("Failed to send email to {} after 2 attempts", to, lastException);
        return Map.of("ok", false, "error", "Failed to send email: " +
                (lastException != null ? lastException.getMessage() : "Unknown error"));
    }

    private Response sendEmailAttempt(String to, String subject, String htmlContent) throws IOException {
        // Build email using SendGrid objects
        Email from = new Email(fromEmail);
        Email toEmail = new Email(to);
        Content content = new Content("text/html", htmlContent);

        Mail mail = new Mail(from, subject, toEmail, content);

        // Set reply-to if configured
        if (replyToEmail != null && !replyToEmail.isEmpty()) {
            mail.setReplyTo(new Email(replyToEmail));
        }

        // Create SendGrid request
        Request request = new Request();
        request.setMethod(Method.POST);
        request.setEndpoint("mail/send");
        request.setBody(mail.build());

        // Send via SendGrid HTTP API
        return sendGrid.api(request);
    }
}