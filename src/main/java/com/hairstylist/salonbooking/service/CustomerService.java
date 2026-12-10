
package com.hairstylist.salonbooking.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.repository.CustomerRepository;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(CustomerRepository customerRepository,
                           PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Customer saveCustomer(Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException("Customer details are required.");
        }

        if (customer.getName() == null
                || customer.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required.");
        }

        if (customer.getName().trim().length() > 100) {
            throw new IllegalArgumentException("Name is too long.");
        }

        String email = normalizeEmail(customer.getEmail());

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Please enter a valid email.");
        }

        if (customer.getPassword() == null
                || customer.getPassword().length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        if (customerRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "An account with this email already exists.");
        }

        customer.setName(customer.getName().trim());
        customer.setEmail(email);
        customer.setRole("CUSTOMER");
        customer.setPassword(
                passwordEncoder.encode(customer.getPassword()));

        return customerRepository.save(customer);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public boolean loginCustomer(String email, String password) {

        if (email == null || password == null) {
            return false;
        }

        return customerRepository.findByEmail(normalizeEmail(email))
                .map(customer ->
                        passwordEncoder.matches(
                                password, customer.getPassword()))
                .orElse(false);
    }
    
    
    
    
    public List<Customer> searchCustomers(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllCustomers();
        }

        String search = keyword.trim();

        return customerRepository
                .findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        search, search);
    }
    
    
    
    

    public Customer getCustomerByEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        return customerRepository.findByEmail(normalizeEmail(email))
                .orElse(null);
    }

    // Get customer by ID
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found"));
    }

    // Update customer profile
    public Customer updateCustomerProfile(
            Long id,
            String name,
            String email,
            String phone) {

        Customer customer = getCustomerById(id);

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }

        String cleanedEmail = normalizeEmail(email);

        if (customerRepository.existsByEmailAndIdNot(cleanedEmail, id)) {
            throw new IllegalArgumentException(
                    "This email is already registered.");
        }

        customer.setName(name.trim());
        customer.setEmail(cleanedEmail);
        customer.setPhone(phone);

        return customerRepository.save(customer);
    }

    // Change customer password
    public void changePassword(
            Long id,
            String currentPassword,
            String newPassword) {

        Customer customer = getCustomerById(id);

        if (currentPassword == null || currentPassword.isBlank()) {
            throw new IllegalArgumentException(
                    "Current password is required.");
        }

        if (!passwordEncoder.matches(
                currentPassword, customer.getPassword())) {

            throw new IllegalArgumentException(
                    "Current password is incorrect.");
        }

        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException(
                    "New password must contain at least 8 characters.");
        }

        if (passwordEncoder.matches(newPassword, customer.getPassword())) {
            throw new IllegalArgumentException(
                    "New password must be different from your current password.");
        }

        customer.setPassword(passwordEncoder.encode(newPassword));

        customerRepository.save(customer);
    }
    
    private String normalizeEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }
}
