
package com.hairstylist.salonbooking;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.repository.CustomerRepository;
import com.hairstylist.salonbooking.repository.SalonServiceRepository;
import com.hairstylist.salonbooking.service.SalonServiceService;

@Component
public class DataLoader implements CommandLineRunner {

    private final SalonServiceService salonServiceService;
    private final SalonServiceRepository salonServiceRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(
            SalonServiceService salonServiceService,
            SalonServiceRepository salonServiceRepository,
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder) {

        this.salonServiceService = salonServiceService;
        this.salonServiceRepository = salonServiceRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        // Insert salon services
        if (salonServiceRepository.count() == 0) {

            salonServiceService.addService(
                "Haircut",
                "Professional haircut and styling",
                new BigDecimal("500.00"), 45);

            salonServiceService.addService(
                "Hair Spa",
                "Relaxing hair spa treatment",
                new BigDecimal("1000.00"), 60);

            salonServiceService.addService(
                "Hair Coloring",
                "Professional hair coloring",
                new BigDecimal("2000.00"), 90);

            salonServiceService.addService(
                "Keratin Treatment",
                "Smooth and shiny hair treatment",
                new BigDecimal("3500.00"), 120);
        }

        // Create admin account
        String adminEmail = "admin@glowandgrace.com";

        if (!customerRepository.existsByEmail(adminEmail)) {

            Customer admin = new Customer();

            admin.setName("Glow & Grace Admin");
            admin.setEmail(adminEmail);
            admin.setPhone("9999999999");
            admin.setPassword(
                passwordEncoder.encode("GlowAdmin@123"));
            admin.setRole("ADMIN");

            customerRepository.save(admin);

            System.out.println("Admin account created successfully!");
        }
    }
}
