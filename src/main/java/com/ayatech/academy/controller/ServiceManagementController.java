package com.ayatech.academy.controller;

import com.ayatech.academy.document.UserPreference;
import com.ayatech.academy.entity.TrainingService;
import com.ayatech.academy.repository.TrainingServiceRepository;
import com.ayatech.academy.repository.UserPreferenceRepository;
import com.ayatech.academy.service.AuditService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

// Controller for viewing, adding, editing, and deleting training courses
@Controller
@RequestMapping("/services")
public class ServiceManagementController {

    private final TrainingServiceRepository serviceRepository;
    private final UserPreferenceRepository preferenceRepository;
    private final AuditService logService;

    // Constructor injection for repositories and audit service
    public ServiceManagementController(TrainingServiceRepository serviceRepository,
                                       UserPreferenceRepository preferenceRepository,
                                       AuditService logService) {
        this.serviceRepository = serviceRepository;
        this.preferenceRepository = preferenceRepository;
        this.logService = logService;
    }

    // Show courses list with search by title, category filter, sorting, and pagination
    @GetMapping
    public String listServices(@RequestParam(defaultValue = "") String keyword,
                               @RequestParam(defaultValue = "") String category,
                               @RequestParam(defaultValue = "id") String sortBy,
                               @RequestParam(defaultValue = "asc") String sortDir,
                               @RequestParam(defaultValue = "0") int page,
                               Authentication auth,
                               Model model) {
        int pageSize = preferenceRepository.findByUserEmail(auth.getName())
                .map(UserPreference::getPageSize).orElse(5);

        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, pageSize, sort);

        Page<TrainingService> servicePage = serviceRepository
                .findByTitleContainingIgnoreCaseAndCategoryContainingIgnoreCase(keyword, category, pageable);

        model.addAttribute("servicePage", servicePage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "services";
    }

    // Open the empty form to add a new course
    @GetMapping("/new")
    public String newServiceForm(Model model) {
        model.addAttribute("trainingService", new TrainingService());
        return "service-form";
    }

    // Open the form filled with existing course data for editing
    @GetMapping("/edit/{id}")
    public String editServiceForm(@PathVariable Long id, Model model) {
        TrainingService service = serviceRepository.findById(id).orElseThrow();
        model.addAttribute("trainingService", service);
        return "service-form";
    }

    // Validate and save a new or updated course in MySQL
    @PostMapping("/save")
    public String saveService(@Valid @ModelAttribute("trainingService") TrainingService trainingService,
                              BindingResult result,
                              Authentication auth,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "service-form";
        }
        boolean isNew = (trainingService.getId() == null);
        serviceRepository.save(trainingService);
        logService.log(auth.getName(), isNew ? "CREATE_SERVICE" : "UPDATE_SERVICE",
                "Saved service: " + trainingService.getTitle());
        redirectAttributes.addFlashAttribute("successMessage", "Course saved successfully!");
        return "redirect:/services";
    }

    // Delete a course if it has no linked appointments
    @PostMapping("/delete/{id}")
    public String deleteService(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            serviceRepository.deleteById(id);
            logService.log(auth.getName(), "DELETE_SERVICE", "Deleted service ID #" + id);
            redirectAttributes.addFlashAttribute("successMessage", "Course deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot delete this course because it is linked to existing appointments.");
        }
        return "redirect:/services";
    }

    // Public REST API endpoint that returns all courses as JSON
    @GetMapping("/api")
    @ResponseBody
    public List<TrainingService> getServicesApi() {
        return serviceRepository.findAll();
    }
}

