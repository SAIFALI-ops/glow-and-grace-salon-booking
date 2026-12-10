
package com.hairstylist.salonbooking.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger =
            LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String senderEmail;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Existing forgot-password email
    public void sendPasswordResetEmail(
            String email,
            String customerName,
            String token) {

        String resetLink = baseUrl + "/reset-password?token=" + token;

        String body =
                "Hello " + customerName + ",\n\n"
                + "We received a request to reset your password.\n\n"
                + "Click the link below to create a new password:\n\n"
                + resetLink + "\n\n"
                + "This link will expire in 15 minutes "
                + "and can only be used once.\n\n"
                + "If you did not request this, please ignore this email.\n\n"
                + "Regards,\n"
                + "Glow & Grace Salon";

        sendEmail(
                email,
                "Glow & Grace - Password Reset",
                body);
    }

    // Email when a customer books an appointment
    public void sendBookingEmail(
            String email,
            String customerName,
            String date,
            String time) {

        String body =
                "Hello " + customerName + ",\n\n"
                + "Thank you for choosing Glow & Grace Salon!\n\n"
                + "Your appointment request has been received successfully.\n\n"
                + "Appointment Details:\n"
                + "Date: " + date + "\n"
                + "Time: " + time + "\n"
                + "Status: PENDING - Awaiting confirmation\n\n"
                + "We will notify you once the salon confirms your appointment.\n\n"
                + "Regards,\n"
                + "Glow & Grace Salon";

        sendEmail(
                email,
                "Glow & Grace - Appointment Booking Received",
                body);
    }

    // Email when the salon confirms an appointment
    public void sendConfirmationEmail(
            String email,
            String customerName,
            String date,
            String time) {

        String body =
                "Hello " + customerName + ",\n\n"
                + "Great news! Your appointment has been confirmed.\n\n"
                + "Appointment Details:\n"
                + "Date: " + date + "\n"
                + "Time: " + time + "\n"
                + "Status: CONFIRMED\n\n"
                + "We look forward to seeing you!\n\n"
                + "Regards,\n"
                + "Glow & Grace Salon";

        sendEmail(
                email,
                "Glow & Grace - Appointment Confirmed",
                body);
    }

    // Email when an appointment is cancelled
    public void sendCancellationEmail(
            String email,
            String customerName,
            String date,
            String time,
            boolean cancelledBySalon) {

        String cancellationMessage = cancelledBySalon
                ? "Your appointment has been cancelled by the salon."
                : "Your appointment cancellation has been processed successfully.";

        String body =
                "Hello " + customerName + ",\n\n"
                + cancellationMessage + "\n\n"
                + "Appointment Details:\n"
                + "Date: " + date + "\n"
                + "Time: " + time + "\n"
                + "Status: CANCELLED\n\n"
                + "If you have questions, please contact Glow & Grace Salon.\n\n"
                + "Regards,\n"
                + "Glow & Grace Salon";

        sendEmail(
                email,
                "Glow & Grace - Appointment Cancelled",
                body);
    }

    // Email when an appointment is rescheduled
    public void sendRescheduleEmail(
            String email,
            String customerName,
            String oldDate,
            String oldTime,
            String newDate,
            String newTime) {

        String body =
                "Hello " + customerName + ",\n\n"
                + "Your appointment has been rescheduled successfully.\n\n"
                + "Previous Appointment:\n"
                + "Date: " + oldDate + "\n"
                + "Time: " + oldTime + "\n\n"
                + "Updated Appointment:\n"
                + "Date: " + newDate + "\n"
                + "Time: " + newTime + "\n\n"
                + "Status: PENDING - Awaiting confirmation\n\n"
                + "Regards,\n"
                + "Glow & Grace Salon";

        sendEmail(
                email,
                "Glow & Grace - Appointment Rescheduled",
                body);
    }

    // Common method used by all email methods
    private void sendEmail(
            String recipient,
            String subject,
            String body) {

        if (senderEmail == null || senderEmail.isBlank()) {
            logger.warn("Email not sent because MAIL_USERNAME is not configured.");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(senderEmail);
            message.setTo(recipient);
            message.setSubject(subject);
            message.setText(body);

            mailSender.send(message);

            logger.info("Email successfully sent to {}", recipient);

        } catch (MailException exception) {
            logger.error(
                    "Unable to send email to {}. Appointment processing will continue.",
                    recipient,
                    exception);
        }
    }
}
