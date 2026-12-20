package com.ayatech.academy.controller;

import com.ayatech.academy.document.UserPreference;
import com.ayatech.academy.entity.Appointment;
import com.ayatech.academy.entity.User;
import com.ayatech.academy.repository.AppointmentRepository;
import com.ayatech.academy.repository.TrainingServiceRepository;
import com.ayatech.academy.repository.UserPreferenceRepository;
import com.ayatech.academy.repository.UserRepository;
import com.ayatech.academy.service.AuditService;
import com.ayatech.academy.service.AppointmentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;


// Controller for booking, listing, editing, deleting, and bulk-updating appointments
@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final TrainingServiceRepository serviceRepository;
    private final UserPreferenceRepository preferenceRepository;
    private final AuditService logService;

    // Constructor injection for services and repositories
    public AppointmentController(AppointmentService appointmentService,
                                 AppointmentRepository appointmentRepository,
                                 UserRepository userRepository,
                                 TrainingServiceRepository serviceRepository,
                                 UserPreferenceRepository preferenceRepository,
                                 AuditService logService) {
        this.appointmentService = appointmentService;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.preferenceRepository = preferenceRepository;
        this.logService = logService;
    }

    // Show appointments list with search, status filter, sorting, and pagination
    @GetMapping
    public String listAppointments(@RequestParam(defaultValue = "") String status,
                                   @RequestParam(defaultValue = "") String keyword,
                                   @RequestParam(defaultValue = "appointmentTime") String sortBy,
                                   @RequestParam(defaultValue = "desc") String sortDir,
                                   @RequestParam(defaultValue = "0") int page,
                                   Authentication auth,
                                   Model model) {
        User currentUser = userRepository.findByEmail(auth.getName()).orElseThrow();
        int pageSize = preferenceRepository.findByUserEmail(auth.getName())
                .map(UserPreference::getPageSize).orElse(5);

        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, pageSize, sort);

        Page<Appointment> appointmentPage = appointmentService.getAppointmentsForUser(
                currentUser.getEmail(), currentUser.getRole(), status, keyword, pageable);

        model.addAttribute("appointmentPage", appointmentPage);
        model.addAttribute("status", status);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("instructors", userRepository.findByRole("INSTRUCTOR"));
        model.addAttribute("services", serviceRepository.findAll());
        return "appointments";
    }

    // Book a new appointment after checking that the date is in the future
    @PostMapping("/book")
    public String bookAppointment(@RequestParam Long instructorId,
                                  @RequestParam Long serviceId,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime appointmentTime,
                                  @RequestParam(defaultValue = "") String notes,
                                  Authentication auth,
                                  RedirectAttributes redirectAttributes) {
        if (appointmentTime.isBefore(LocalDateTime.now())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Appointment date and time must be in the future.");
            return "redirect:/appointments";
        }
        appointmentService.bookAppointment(auth.getName(), instructorId, serviceId, appointmentTime, notes);
        redirectAttributes.addFlashAttribute("successMessage",
                "Appointment booked! Weather info added and confirmation email sent.");
        return "redirect:/appointments";
    }

    // Apply one action (Confirm, Complete, Cancel, or Delete) to multiple selected appointments
    @PostMapping("/bulk")
    public String bulkUpdate(@RequestParam(required = false) List<Long> selectedIds,
                             @RequestParam String bulkAction,
                             Authentication auth,
                             RedirectAttributes redirectAttributes) {
        if (selectedIds == null || selectedIds.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select at least one appointment.");
            return "redirect:/appointments";
        }
        int count = appointmentService.executeBulkAction(selectedIds, bulkAction, auth.getName());
        redirectAttributes.addFlashAttribute("successMessage",
                "Updated " + count + " appointments (" + bulkAction + ").");
        return "redirect:/appointments";
    }

    // Update the status of a single appointment (used when a student cancels a pending session)
    @PostMapping("/status/{id}")
    public String updateSingleAppointmentStatus(@PathVariable Long id,
                                                @RequestParam String newStatus,
                                                Authentication auth,
                                                RedirectAttributes redirectAttributes) {
        appointmentService.executeBulkAction(List.of(id), newStatus, auth.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Appointment #" + id + " updated to " + newStatus);
        return "redirect:/appointments";
    }

    // Open the edit form for a specific appointment
    @GetMapping("/edit/{id}")
    public String editAppointmentForm(@PathVariable Long id, Model model) {
        Appointment appointment = appointmentRepository.findById(id).orElseThrow();
        model.addAttribute("appointment", appointment);
        model.addAttribute("services", serviceRepository.findAll());
        model.addAttribute("instructors", userRepository.findByRole("INSTRUCTOR"));
        return "appointment-form";
    }

    // Save updated appointment details in MySQL and record the action in MongoDB
    @PostMapping("/update/{id}")
    public String updateAppointment(@PathVariable Long id,
                                    @RequestParam Long serviceId,
                                    @RequestParam Long instructorId,
                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime appointmentTime,
                                    @RequestParam String status,
                                    @RequestParam(required = false) String notes,
                                    Authentication auth,
                                    RedirectAttributes redirectAttributes) {
        Appointment app = appointmentRepository.findById(id).orElseThrow();
        app.setService(serviceRepository.findById(serviceId).orElseThrow());
        app.setInstructor(userRepository.findById(instructorId).orElseThrow());
        app.setAppointmentTime(appointmentTime);
        app.setStatus(status);
        app.setNotes(notes);
        appointmentRepository.save(app);

        logService.log(auth.getName(), "UPDATE_APPOINTMENT", "Updated appointment #" + id + " (" + status + ")");
        redirectAttributes.addFlashAttribute("successMessage", "Appointment #" + id + " updated!");
        return "redirect:/appointments";
    }

    // Delete a single appointment from MySQL and log the action in MongoDB
    @PostMapping("/delete/{id}")
    public String deleteSingleAppointment(@PathVariable Long id,
                                          Authentication auth,
                                          RedirectAttributes redirectAttributes) {
        appointmentRepository.deleteById(id);
        logService.log(auth.getName(), "DELETE_APPOINTMENT", "Deleted appointment #" + id);
        redirectAttributes.addFlashAttribute("successMessage", "Appointment #" + id + " deleted.");
        return "redirect:/appointments";
    }
}

