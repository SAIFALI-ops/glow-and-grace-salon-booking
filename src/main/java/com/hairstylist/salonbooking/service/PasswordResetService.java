package com.hairstylist.salonbooking.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.entity.PasswordResetToken;
import com.hairstylist.salonbooking.repository.CustomerRepository;
import com.hairstylist.salonbooking.repository.PasswordResetTokenRepository;

@Service
public class PasswordResetService {

    private final CustomerRepository customerRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            CustomerRepository customerRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder) {

        this.customerRepository = customerRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new IllegalStateException("Token hashing failed", e);
        }
    }

    @Transactional
    public String createResetToken(String email) {

        Customer customer = customerRepository
                .findByEmail(email.trim())
                .orElse(null);

        if (customer == null) {
            return null;
        }

        // Remove previous reset tokens
        tokenRepository.deleteByCustomer_Id(customer.getId());

        // Generate secure random token
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        PasswordResetToken resetToken = new PasswordResetToken();

        resetToken.setTokenHash(hashToken(token));
        resetToken.setCustomer(customer);
        resetToken.setExpiryDate(
                LocalDateTime.now().plusMinutes(15));

        resetToken.setUsed(false);

        tokenRepository.save(resetToken);

        return token;
    }

    @Transactional(readOnly = true)
    public boolean isValidToken(String token) {

        if (token == null || token.isBlank()) {
            return false;
        }

        String tokenHash = hashToken(token);

        PasswordResetToken resetToken = tokenRepository
                .findByTokenHash(tokenHash)
                .orElse(null);

        return resetToken != null
                && !resetToken.isUsed()
                && resetToken.getExpiryDate().isAfter(LocalDateTime.now());
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {

        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        String tokenHash = hashToken(token);

        PasswordResetToken resetToken = tokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid or expired reset link."));

        if (resetToken.isUsed()
                || !resetToken.getExpiryDate()
                        .isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "This reset link has expired or has already been used.");
        }

        Customer customer = resetToken.getCustomer();

        customer.setPassword(
                passwordEncoder.encode(newPassword));

        customerRepository.save(customer);

        // Mark token as used
        resetToken.setUsed(true);

        tokenRepository.save(resetToken);
    }
}