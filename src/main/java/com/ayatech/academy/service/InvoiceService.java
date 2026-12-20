package com.ayatech.academy.service;

import com.ayatech.academy.entity.Invoice;
import com.ayatech.academy.entity.TrainingService;
import com.ayatech.academy.entity.User;
import com.ayatech.academy.repository.InvoiceRepository;
import com.ayatech.academy.repository.TrainingServiceRepository;
import com.ayatech.academy.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

// Service class that calculates invoice totals (subtotal, discount, 10% tax) and saves the invoice
@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final UserRepository userRepository;
    private final TrainingServiceRepository serviceRepository;
    private final AuditService logService;

    // Constructor injection for repositories and audit service
    public InvoiceService(InvoiceRepository invoiceRepository,
                          UserRepository userRepository,
                          TrainingServiceRepository serviceRepository,
                          AuditService logService) {
        this.invoiceRepository = invoiceRepository;
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.logService = logService;
    }

    // Calculate subtotal, apply discount, add 10% tax, save invoice in MySQL, and log in MongoDB
    @Transactional
    public Invoice generateInvoice(Long studentId, List<Long> serviceIds, Double discountPercent, String actorEmail) {
        User student = userRepository.findById(studentId).orElseThrow();
        List<TrainingService> selectedServices = serviceRepository.findAllById(serviceIds);

        // 1. Add prices of all selected courses
        double subtotal = selectedServices.stream()
                .mapToDouble(TrainingService::getPrice)
                .sum();

        // 2. Apply discount percentage (between 0% and 100%)
        double validDiscount = (discountPercent == null || discountPercent < 0) ? 0.0 : Math.min(discountPercent, 100.0);
        double discountedAmount = subtotal - (subtotal * (validDiscount / 100.0));

        // 3. Calculate 10% tax and final total rounded to 2 decimal places
        double taxAmount = Math.round((discountedAmount * 0.10) * 100.0) / 100.0;
        double totalAmount = Math.round((discountedAmount + taxAmount) * 100.0) / 100.0;

        // 4. Join selected course names into one string
        String names = selectedServices.stream()
                .map(TrainingService::getTitle)
                .collect(Collectors.joining(", "));

        Invoice invoice = new Invoice();
        invoice.setStudent(student);
        invoice.setServiceNames(names);
        invoice.setSubtotal(subtotal);
        invoice.setDiscountPercent(validDiscount);
        invoice.setTaxAmount(taxAmount);
        invoice.setTotalAmount(totalAmount);

        Invoice saved = invoiceRepository.save(invoice);
        logService.log(actorEmail, "GENERATE_INVOICE",
                "Created Invoice #" + saved.getId() + " for " + student.getFullName() + " | Total: $" + totalAmount);
        return saved;
    }
}
