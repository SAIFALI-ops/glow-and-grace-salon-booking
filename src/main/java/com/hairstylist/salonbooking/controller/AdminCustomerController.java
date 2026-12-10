
package com.hairstylist.salonbooking.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.service.CustomerService;

@Controller
@RequestMapping("/admin/customers")
public class AdminCustomerController {

    private final CustomerService customerService;

    public AdminCustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // Display and search customers
    @GetMapping
    public String viewCustomers(
            @RequestParam(required = false) String keyword,
            Model model) {

        model.addAttribute(
                "customers",
                customerService.searchCustomers(keyword));

        model.addAttribute("keyword", keyword);

        return "admin-customers";
    }

    // Display individual customer details
    @GetMapping("/{id}")
    public String viewCustomerDetails(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            Customer customer = customerService.getCustomerById(id);

            model.addAttribute("customer", customer);

            return "admin-customer-details";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", "Customer not found.");

            return "redirect:/admin/customers";
        }
    }
}
