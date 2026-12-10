
package com.hairstylist.salonbooking.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hairstylist.salonbooking.entity.Appointment;
import com.hairstylist.salonbooking.entity.Customer;
import com.hairstylist.salonbooking.service.AppointmentService;
import com.hairstylist.salonbooking.service.CustomerService;
import com.hairstylist.salonbooking.service.SalonServiceService;

@Controller
public class AdminController {

    private final CustomerService customerService;
    private final AppointmentService appointmentService;
    private final SalonServiceService salonServiceService;

    public AdminController(
            CustomerService customerService,
            AppointmentService appointmentService,
            SalonServiceService salonServiceService) {

        this.customerService = customerService;
        this.appointmentService = appointmentService;
        this.salonServiceService = salonServiceService;
    }

    // Admin Dashboard
    @GetMapping("/admin")
    public String adminDashboard(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String date,
            Model model) {

        List<Customer> customers = customerService.getAllCustomers();
        List<Appointment> allAppointments =
                appointmentService.getAllAppointments();
        
     // Count confirmed appointments
        long confirmedAppointments = allAppointments.stream()
                .filter(a -> "CONFIRMED".equals(a.getStatus()))
                .count();
        
     // Count completed appointments
        long completedAppointments = allAppointments.stream()
                .filter(a -> "COMPLETED".equals(a.getStatus()))
                .count();

        // Count today's appointments
        long todayAppointments = allAppointments.stream()
                .filter(a -> LocalDate.now().equals(a.getAppointmentDate()))
                .count();

        model.addAttribute("confirmedAppointments", confirmedAppointments);
        model.addAttribute("completedAppointments", completedAppointments);
        model.addAttribute("todayAppointments", todayAppointments);

        List<Appointment> filteredAppointments = allAppointments;

        // Search by customer name
        if (name != null && !name.trim().isEmpty()) {

            String searchName = name.trim().toLowerCase();

            filteredAppointments = filteredAppointments.stream()
                    .filter(a -> a.getCustomer().getName()
                            .toLowerCase().contains(searchName))
                    .toList();
        }

        // Filter by appointment status
        if (status != null && !status.isEmpty()
                && !"ALL".equals(status)) {

            filteredAppointments = filteredAppointments.stream()
                    .filter(a -> status.equals(a.getStatus()))
                    .toList();
        }

        // Filter by appointment date
        if (date != null && !date.isBlank()) {
            try {
                LocalDate selectedDate = LocalDate.parse(date);

                filteredAppointments = filteredAppointments.stream()
                        .filter(a -> a.getAppointmentDate().equals(selectedDate))
                        .toList();

            } catch (java.time.format.DateTimeParseException e) {
                model.addAttribute("errorMessage", "Please provide a valid date.");
                date = "";
            }
        }

        // Dashboard statistics
        model.addAttribute("totalCustomers", customers.size());
        model.addAttribute("totalAppointments", allAppointments.size());

        model.addAttribute("pendingAppointments",
                allAppointments.stream()
                        .filter(a -> "PENDING".equals(a.getStatus())).count());

        model.addAttribute("cancelledAppointments",
                allAppointments.stream()
                        .filter(a -> "CANCELLED".equals(a.getStatus())).count());

        // Dashboard data
        model.addAttribute("appointments", filteredAppointments);
        model.addAttribute("customers", customers);
        model.addAttribute("services", salonServiceService.getAllServices());

        // Preserve selected filters
        model.addAttribute("searchName", name);
        model.addAttribute("selectedStatus",
                status == null ? "ALL" : status);
        model.addAttribute("selectedDate", date);

        return "admin-dashboard";
    }

    // View Appointment Details
    @GetMapping("/admin/appointment/{id}")
    public String viewAppointmentDetails(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            Appointment appointment =
                    appointmentService.getAppointmentById(id);

            model.addAttribute("appointment", appointment);

            return "appointment-details";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin";
        }
    }

    // Update Appointment Status
    @PostMapping("/admin/update-status")
    public String updateAppointmentStatus(
            @RequestParam Long appointmentId,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {

        try {
            appointmentService.updateAppointmentStatus(
                    appointmentId, status);

            redirectAttributes.addFlashAttribute(
                    "success", "Appointment status updated successfully!");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin";
    }

    // Add New Salon Service


		@PostMapping("/admin/add-service")
		public String addService(
		        @RequestParam(required = false) String name,
		        @RequestParam(required = false) String description,
		        @RequestParam(required = false) BigDecimal price,
		        @RequestParam(required = false) Integer duration,
		        RedirectAttributes redirectAttributes) {
		
		    try {
		        salonServiceService.addService(
		                name, description, price, duration);
		
		        redirectAttributes.addFlashAttribute(
		                "success", "New salon service added successfully!");
		
		    } catch (IllegalArgumentException e) {
		        redirectAttributes.addFlashAttribute(
		                "error", e.getMessage());
		    }
		
		    return "redirect:/admin";
		}


    // Open Edit Service Page
    @GetMapping("/admin/edit-service/{id}")
    public String editService(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            model.addAttribute(
                    "service", salonServiceService.getServiceById(id));

            return "edit-service";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin";
        }
    }

    
    
    // Update Existing Service
	@PostMapping("/admin/update-service")
	public String updateService(
	        @RequestParam Long id,
	        @RequestParam(required = false) String name,
	        @RequestParam(required = false) String description,
	        @RequestParam(required = false) BigDecimal price,
	        @RequestParam(required = false) Integer duration,
	        RedirectAttributes redirectAttributes) {
	
	    try {
	        salonServiceService.updateService(
	                id, name, description, price, duration);
	
	        redirectAttributes.addFlashAttribute(
	                "success", "Service updated successfully!");
	
	        return "redirect:/admin";
	
	    } catch (IllegalArgumentException e) {
	
	        redirectAttributes.addFlashAttribute(
	                "error", e.getMessage());
	
	        // Preserve values entered by the admin
	        redirectAttributes.addFlashAttribute("name", name);
	        redirectAttributes.addFlashAttribute("description", description);
	        redirectAttributes.addFlashAttribute("price", price);
	        redirectAttributes.addFlashAttribute("duration", duration);
	
	        return "redirect:/admin/edit-service/" + id;
	    }
	}



    // Delete Existing Service
    @PostMapping("/admin/delete-service/{id}")
    public String deleteService(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            salonServiceService.deleteService(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Service deleted successfully!");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin";
    }
}
