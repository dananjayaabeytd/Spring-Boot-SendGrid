package com.mailsend.mail_send.web;

import com.mailsend.mail_send.email.SendGridEmailService;
import jakarta.validation.constraints.Email;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Email controller for sending test emails via SendGrid HTTP API
 */
@RestController
@RequestMapping("/api/email")
@RequiredArgsConstructor
@Slf4j
public class EmailController {

    private final SendGridEmailService emailService;

    @PostMapping("/test")
    public Map<String, Object> sendTestEmail(
            @RequestParam("to") @Email(message = "Invalid email format") String to,
            @RequestParam(value = "subject", required = false) String customSubject,
            @RequestParam(value = "message", required = false) String customMessage) {

        log.info("Received test email request for: {} with subject: {}", to, customSubject);

        // Use custom subject or default
        String subject = (customSubject != null && !customSubject.trim().isEmpty())
                ? customSubject
                : "Test Email from Railway Spring Boot App";

        // Build HTML content
        String htmlContent;
        if (customMessage != null && !customMessage.trim().isEmpty()) {
            // Custom message provided
            htmlContent = """
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <meta charset="UTF-8">
                        <title>%s</title>
                        <style>
                            body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px; }
                            .header { background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: white; padding: 20px; border-radius: 8px; text-align: center; margin-bottom: 20px; }
                            .content { background: #f9f9f9; padding: 20px; border-radius: 8px; margin-bottom: 20px; }
                            .footer { text-align: center; font-size: 12px; color: #666; }
                        </style>
                    </head>
                    <body>
                        <div class="header">
                            <h2>📧 Email from Spring Boot App</h2>
                        </div>
                        <div class="content">
                            %s
                        </div>
                        <div class="footer">
                            <p>Sent via SendGrid HTTP API • %s</p>
                            <p><em>Powered by Spring Boot 3.3 & Railway</em></p>
                        </div>
                    </body>
                    </html>
                    """
                    .formatted(subject,
                            customMessage.replace("\n", "<br>"),
                            java.time.LocalDateTime.now());
        } else {
            // Default test message
            htmlContent = """
                    <!DOCTYPE html>
                    <html>
                    <head>
                        <meta charset="UTF-8">
                        <title>Test Email</title>
                        <style>
                            body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; max-width: 600px; margin: 0 auto; padding: 20px; }
                            .header { background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: white; padding: 20px; border-radius: 8px; text-align: center; }
                        </style>
                    </head>
                    <body>
                        <div class="header">
                            <h2>🚀 Test Email from Railway!</h2>
                        </div>
                        <p>Hello! This is a test email sent from a Spring Boot application running on Railway.</p>
                        <p>The email was sent using SendGrid's HTTP API (not SMTP) to ensure reliable delivery on Railway's platform.</p>
                        <hr>
                        <p><em>Sent at: %s</em></p>
                    </body>
                    </html>
                    """
                    .formatted(java.time.LocalDateTime.now());
        }

        return emailService.sendEmail(to, subject, htmlContent);
    }
}