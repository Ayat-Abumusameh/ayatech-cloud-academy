package com.ayatech.academy.controller;

import com.ayatech.academy.entity.User;
import com.ayatech.academy.repository.*;
import com.ayatech.academy.service.AuditService;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;


// Controller for login, student registration, main dashboard stats, and stats JSON API
@Controller
public class AuthAndDashboardController {

    private final UserRepository userRepository;
    private final TrainingServiceRepository serviceRepository;
    private final AppointmentRepository appointmentRepository;
    private final InvoiceRepository invoiceRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService logService;

    // Constructor injection for repositories, password encoder, and audit service
    public AuthAndDashboardController(UserRepository userRepository,
                                      TrainingServiceRepository serviceRepository,
                                      AppointmentRepository appointmentRepository,
                                      InvoiceRepository invoiceRepository,
                                      PasswordEncoder passwordEncoder,
                                      AuditService logService) {
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.appointmentRepository = appointmentRepository;
        this.invoiceRepository = invoiceRepository;
        this.passwordEncoder = passwordEncoder;
        this.logService = logService;
    }

    // Redirect root URL to the dashboard page
    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    // Show the login page
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // Show the student registration form
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    // Validate input and create a new STUDENT account
    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") User user,
                               BindingResult result,
                               RedirectAttributes redirectAttributes) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            result.rejectValue("email", "error.user", "Email is already registered");
        }
        if (result.hasErrors()) {
            return "register";
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("STUDENT");
        user.setActive(true);
        userRepository.save(user);

        logService.log(user.getEmail(), "REGISTER", "New student account registered.");
        redirectAttributes.addFlashAttribute("successMessage", "Registration successful! Please sign in.");
        return "redirect:/login";
    }

    // Load dashboard numbers, chart counts, and recent appointments based on user role
    @GetMapping("/dashboard")
    public String dashboard(org.springframework.security.core.Authentication auth, Model model) {
        User currentUser = userRepository.findByEmail(auth.getName()).orElseThrow();
        String role = currentUser.getRole();
        String email = currentUser.getEmail();

        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalServices", serviceRepository.count());
        model.addAttribute("totalRevenue", invoiceRepository.getTotalRevenue());

        if ("STUDENT".equals(role)) {
            model.addAttribute("totalAppointments", appointmentRepository.countByStudent_Email(email));
            model.addAttribute("pendingCount", appointmentRepository.countByStudent_EmailAndStatus(email, "PENDING"));
            model.addAttribute("confirmedCount", appointmentRepository.countByStudent_EmailAndStatus(email, "CONFIRMED"));
            model.addAttribute("completedCount", appointmentRepository.countByStudent_EmailAndStatus(email, "COMPLETED"));
            model.addAttribute("cancelledCount", appointmentRepository.countByStudent_EmailAndStatus(email, "CANCELLED"));
            model.addAttribute("recentAppointments", appointmentRepository.findTop5ByStudent_EmailOrderByAppointmentTimeDesc(email));
        } else if ("INSTRUCTOR".equals(role)) {
            model.addAttribute("totalAppointments", appointmentRepository.countByInstructor_Email(email));
            model.addAttribute("pendingCount", appointmentRepository.countByInstructor_EmailAndStatus(email, "PENDING"));
            model.addAttribute("confirmedCount", appointmentRepository.countByInstructor_EmailAndStatus(email, "CONFIRMED"));
            model.addAttribute("completedCount", appointmentRepository.countByInstructor_EmailAndStatus(email, "COMPLETED"));
            model.addAttribute("cancelledCount", appointmentRepository.countByInstructor_EmailAndStatus(email, "CANCELLED"));
            model.addAttribute("recentAppointments", appointmentRepository.findTop5ByInstructor_EmailOrderByAppointmentTimeDesc(email));
        } else {
            model.addAttribute("totalAppointments", appointmentRepository.count());
            model.addAttribute("pendingCount", appointmentRepository.countByStatus("PENDING"));
            model.addAttribute("confirmedCount", appointmentRepository.countByStatus("CONFIRMED"));
            model.addAttribute("completedCount", appointmentRepository.countByStatus("COMPLETED"));
            model.addAttribute("cancelledCount", appointmentRepository.countByStatus("CANCELLED"));
            model.addAttribute("recentAppointments", appointmentRepository.findTop5ByOrderByAppointmentTimeDesc());
        }

        return "dashboard";
    }

    // REST API endpoint that returns dashboard stats as JSON (Admin only)
    @GetMapping("/api/stats")
    @ResponseBody
    public Map<String, Object> getDashboardStatsApi() {
        return Map.of(
                "pending", appointmentRepository.countByStatus("PENDING"),
                "confirmed", appointmentRepository.countByStatus("CONFIRMED"),
                "completed", appointmentRepository.countByStatus("COMPLETED"),
                "cancelled", appointmentRepository.countByStatus("CANCELLED"),
                "revenue", invoiceRepository.getTotalRevenue()
        );
    }
}
