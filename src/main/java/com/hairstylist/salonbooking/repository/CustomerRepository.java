
package com.hairstylist.salonbooking.repository;

import java.util.List;
import java.util.Optional;


import org.springframework.data.jpa.repository.JpaRepository;
import com.hairstylist.salonbooking.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    Optional<Customer> findByEmail(String email);
    
    List<Customer> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String name, String email);
}
