package com.mailsend.mail_send.email.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Request record for sending emails
 */
public record SendEmailRequest(
        @NotBlank(message = "To email is required") @Email(message = "To email must be valid") String to,

        String subject,
        String content) {
}