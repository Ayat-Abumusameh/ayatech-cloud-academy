package com.ayatech.academy.controller;

import com.ayatech.academy.document.UserPreference;
import com.ayatech.academy.entity.Invoice;
import com.ayatech.academy.entity.User;
import com.ayatech.academy.repository.*;
import com.ayatech.academy.service.InvoiceService;
import org.springframework.data.domain.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

// Controller for viewing student invoices and creating new invoices with discount and tax
@Controller
@RequestMapping("/invoices")
public class InvoiceController {

    private final InvoiceRepository invoiceRepository;
    private final UserRepository userRepository;
    private final TrainingServiceRepository serviceRepository;
    private final UserPreferenceRepository preferenceRepository;
    private final InvoiceService invoiceService;

    // Constructor injection for repositories and invoice service
    public InvoiceController(InvoiceRepository invoiceRepository,
                             UserRepository userRepository,
                             TrainingServiceRepository serviceRepository,
                             UserPreferenceRepository preferenceRepository,
                             InvoiceService invoiceService) {
        this.invoiceRepository = invoiceRepository;
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.preferenceRepository = preferenceRepository;
        this.invoiceService = invoiceService;
    }

    // Show invoices list: students see only their own invoices, while Admin/Instructor see all and can search
    @GetMapping
    public String listInvoices(@RequestParam(defaultValue = "") String studentName,
                               @RequestParam(defaultValue = "0") int page,
                               Authentication auth,
                               Model model) {
        User currentUser = userRepository.findByEmail(auth.getName()).orElseThrow();
        int pageSize = preferenceRepository.findByUserEmail(auth.getName())
                .map(UserPreference::getPageSize).orElse(5);

        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("issuedAt").descending());
        Page<Invoice> invoicePage = "STUDENT".equals(currentUser.getRole())
                ? invoiceRepository.findByStudent_Email(currentUser.getEmail(), pageable)
                : invoiceRepository.findByStudent_FullNameContainingIgnoreCase(studentName, pageable);

        model.addAttribute("invoicePage", invoicePage);
        model.addAttribute("studentName", studentName);
        model.addAttribute("students", userRepository.findByRole("STUDENT"));
        model.addAttribute("services", serviceRepository.findAll());
        return "invoices";
    }

    // Create a new invoice for a student with selected courses, discount, and 10% tax
    @PostMapping("/generate")
    public String generateInvoice(@RequestParam Long studentId,
                                  @RequestParam(required = false) List<Long> serviceIds,
                                  @RequestParam(defaultValue = "0") Double discountPercent,
                                  Authentication auth,
                                  RedirectAttributes redirectAttributes) {
        if (serviceIds == null || serviceIds.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please select at least one training service.");
            return "redirect:/invoices";
        }
        Invoice invoice = invoiceService.generateInvoice(studentId, serviceIds, discountPercent, auth.getName());
        redirectAttributes.addFlashAttribute("successMessage",
                "Invoice #" + invoice.getId() + " created! Final Total (with 10% tax): $" + invoice.getTotalAmount());
        return "redirect:/invoices";
    }
}
