package com.ayatech.academy.controller;

import com.ayatech.academy.document.UserPreference;
import com.ayatech.academy.entity.User;
import com.ayatech.academy.repository.ActivityLogRepository;
import com.ayatech.academy.repository.UserPreferenceRepository;
import com.ayatech.academy.repository.UserRepository;
import com.ayatech.academy.service.AuditService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

// Controller for managing users, instructors list, activity logs, and user profile settings
@Controller
public class AdminAndProfileController {

    private final UserRepository userRepository;
    private final ActivityLogRepository logRepository;
    private final AuditService logService;
    private final UserPreferenceRepository preferenceRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection for repositories, audit service, and password encoder
    public AdminAndProfileController(UserRepository userRepository,
                                     ActivityLogRepository logRepository,
                                     AuditService logService,
                                     UserPreferenceRepository preferenceRepository,
                                     PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.logRepository = logRepository;
        this.logService = logService;
        this.preferenceRepository = preferenceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Show all instructors to logged-in users
    @GetMapping("/instructors")
    public String listInstructors(Model model) {
        model.addAttribute("instructors", userRepository.findByRole("INSTRUCTOR"));
        return "instructors";
    }

    // Show all users and their roles (Admin only)
    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "users";
    }

    // Create a new user or instructor account by Admin
    @PostMapping("/users/create")
    public String createUserByAdmin(@RequestParam String fullName,
                                    @RequestParam String email,
                                    @RequestParam String password,
                                    @RequestParam String role,
                                    Authentication auth,
                                    RedirectAttributes redirectAttributes) {
        if (fullName == null || fullName.isBlank() || password == null || password.length() < 6) {
            redirectAttributes.addFlashAttribute("errorMessage", "Full name is required and password must be at least 6 characters.");
            return "redirect:/users";
        }
        if (userRepository.findByEmail(email).isPresent()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Email is already registered.");
            return "redirect:/users";
        }
        if (!List.of("ADMIN", "INSTRUCTOR", "STUDENT").contains(role)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid role selected.");
            return "redirect:/users";
        }

        User newUser = new User();
        newUser.setFullName(fullName);
        newUser.setEmail(email);
        newUser.setPassword(passwordEncoder.encode(password));
        newUser.setRole(role);
        newUser.setActive(true);
        userRepository.save(newUser);

        logService.log(auth.getName(), "CREATE_USER", "Created " + role + " account: " + email);
        redirectAttributes.addFlashAttribute("successMessage", role + " account created successfully!");
        return "redirect:/users";
    }

    // Change a user's role (Admin only)
    @PostMapping("/users/role/{id}")
    public String changeUserRole(@PathVariable Long id,
                                 @RequestParam String role,
                                 Authentication auth,
                                 RedirectAttributes redirectAttributes) {
        if (!List.of("ADMIN", "INSTRUCTOR", "STUDENT").contains(role)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid role selected.");
            return "redirect:/users";
        }
        User user = userRepository.findById(id).orElseThrow();
        user.setRole(role);
        userRepository.save(user);
        logService.log(auth.getName(), "CHANGE_ROLE", "Changed role of " + user.getEmail() + " to " + role);
        redirectAttributes.addFlashAttribute("successMessage", "User role updated.");
        return "redirect:/users";
    }

    // Enable or disable a user account (Admin only)
    @PostMapping("/users/toggle/{id}")
    public String toggleUserStatus(@PathVariable Long id,
                                   Authentication auth,
                                   RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(id).orElseThrow();
        user.setActive(!user.isActive());
        userRepository.save(user);
        logService.log(auth.getName(), "TOGGLE_USER", "Changed active status for " + user.getEmail() + " to " + user.isActive());
        redirectAttributes.addFlashAttribute("successMessage", "User status updated.");
        return "redirect:/users";
    }

    // Show activity logs from MongoDB with search and pagination (Admin only)
    @GetMapping("/logs")
    public String viewLogs(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "") String action,
                           Authentication auth,
                           Model model) {
        UserPreference pref = preferenceRepository.findByUserEmail(auth.getName()).orElse(new UserPreference());
        Pageable pageable = PageRequest.of(page, pref.getPageSize());
        model.addAttribute("logPage", logRepository.findByActionContainingIgnoreCaseOrderByTimestampDesc(action, pageable));
        model.addAttribute("action", action);
        return "logs";
    }

    // Show current user's profile and saved preferences from MongoDB
    @GetMapping("/profile")
    public String viewProfile(Authentication auth, Model model) {
        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        UserPreference pref = preferenceRepository.findByUserEmail(auth.getName()).orElseGet(() -> {
            UserPreference newPref = new UserPreference();
            newPref.setUserEmail(auth.getName());
            return preferenceRepository.save(newPref);
        });
        model.addAttribute("user", user);
        model.addAttribute("pref", pref);
        return "profile";
    }

    // Update user name in MySQL and save theme, page size, and email settings in MongoDB
    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String fullName,
                                @RequestParam String theme,
                                @RequestParam int pageSize,
                                @RequestParam(defaultValue = "false") boolean emailNotifications,
                                Authentication auth,
                                RedirectAttributes redirectAttributes) {
        if (fullName == null || fullName.isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Full name cannot be empty.");
            return "redirect:/profile";
        }

        User user = userRepository.findByEmail(auth.getName()).orElseThrow();
        user.setFullName(fullName);
        userRepository.save(user);

        UserPreference pref = preferenceRepository.findByUserEmail(auth.getName()).orElse(new UserPreference());
        pref.setUserEmail(auth.getName());
        pref.setTheme(theme);
        pref.setPageSize(pageSize);
        pref.setEmailNotifications(emailNotifications);
        preferenceRepository.save(pref);

        logService.log(auth.getName(), "UPDATE_PREFERENCES", "Updated profile and settings (Theme: " + theme + ", PageSize: " + pageSize + ")");
        redirectAttributes.addFlashAttribute("successMessage", "Profile and preferences saved!");
        return "redirect:/profile";
    }
}
