
package com.hairstylist.salonbooking.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.service.CustomerService;

import jakarta.servlet.http.HttpSession;

@Controller
public class ProfileController {

    private final CustomerService customerService;

    public ProfileController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/profile")
    public String viewProfile(HttpSession session, Model model) {

        Customer loggedInCustomer =
                (Customer) session.getAttribute("loggedInCustomer");

        if (loggedInCustomer == null) {
            return "redirect:/login";
        }

        Customer customer =
                customerService.getCustomerById(loggedInCustomer.getId());

        model.addAttribute("customer", customer);

        return "profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Customer loggedInCustomer =
                (Customer) session.getAttribute("loggedInCustomer");

        if (loggedInCustomer == null) {
            return "redirect:/login";
        }

        try {
            Customer updatedCustomer =
                    customerService.updateCustomerProfile(
                            loggedInCustomer.getId(),
                            name,
                            email,
                            phone);

            session.setAttribute("loggedInCustomer", updatedCustomer);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Profile updated successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/profile";
    }
    

	@PostMapping("/profile/change-password")
	public String changePassword(
	        @RequestParam String currentPassword,
	        @RequestParam String newPassword,
	        @RequestParam String confirmPassword,
	        HttpSession session,
	        RedirectAttributes redirectAttributes) {
	
	    Customer loggedInCustomer =
	            (Customer) session.getAttribute("loggedInCustomer");
	
	    if (loggedInCustomer == null) {
	        return "redirect:/login";
	    }
	
	    try {
	        if (!newPassword.equals(confirmPassword)) {
	            throw new IllegalArgumentException(
	                    "New password and confirm password do not match.");
	        }
	
	        customerService.changePassword(
	                loggedInCustomer.getId(),
	                currentPassword,
	                newPassword);
	
	        redirectAttributes.addFlashAttribute(
	                "successMessage", "Password changed successfully!");
	
	    } catch (IllegalArgumentException e) {
	
	        redirectAttributes.addFlashAttribute(
	                "errorMessage", e.getMessage());
	    }
	
	    return "redirect:/profile";
	}

}
