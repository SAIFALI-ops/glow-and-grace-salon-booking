
package com.hairstylist.salonbooking.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.service.CustomerService;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public Customer addCustomer(@RequestBody Customer customer) {
        return customerService.saveCustomer(customer);
    }

    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }
}
