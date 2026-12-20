package com.ayatech.academy.repository;

import com.ayatech.academy.entity.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

// @Query(...): Allows us to write a custom JPQL query to calculate the total revenue (SUM) across all invoices directly in the database, using COALESCE(..., 0) so it safely returns 0 instead of null when the table is empty.

// Repository interface to save, search, and calculate total revenue from invoices in MySQL
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    // Search invoices by student full name with pagination (for Admin and Instructor)
    Page<Invoice> findByStudent_FullNameContainingIgnoreCase(String studentName, Pageable pageable);

    // Get invoices belonging to a specific student email with pagination
    Page<Invoice> findByStudent_Email(String email, Pageable pageable);

    // Calculate the sum of all invoice totals (returns 0 if no invoices exist yet)
    @Query("SELECT COALESCE(SUM(i.totalAmount), 0) FROM Invoice i")
    Double getTotalRevenue();
}
