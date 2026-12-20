package com.ayatech.academy.repository;

import com.ayatech.academy.entity.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// extends JpaRepository<Appointment, Long>: Provides built-in SQL database operations (save, findById, deleteById, count) for the Appointment table without writing SQL code manually.
// Spring Data Derived Queries: Spring automatically turns method names like countByStudent_EmailAndStatus into SELECT COUNT(*) SQL queries filtered by student email and appointment status.

// Repository interface to manage appointments in MySQL (search, filter, count, and pagination)
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Filter all appointments by status and course title (for Admin)
    Page<Appointment> findByStatusContainingIgnoreCaseAndService_TitleContainingIgnoreCase(
            String status, String serviceTitle, Pageable pageable);

    // Filter appointments for a specific student by status and course title
    Page<Appointment> findByStudent_EmailAndStatusContainingIgnoreCaseAndService_TitleContainingIgnoreCase(
            String studentEmail, String status, String serviceTitle, Pageable pageable);

    // Filter appointments for a specific instructor by status and course title
    Page<Appointment> findByInstructor_EmailAndStatusContainingIgnoreCaseAndService_TitleContainingIgnoreCase(
            String instructorEmail, String status, String serviceTitle, Pageable pageable);

    // Dashboard stats and latest 5 appointments for Admin
    long countByStatus(String status);
    List<Appointment> findTop5ByOrderByAppointmentTimeDesc();

    // Dashboard stats and latest 5 appointments for Student
    long countByStudent_Email(String email);
    long countByStudent_EmailAndStatus(String email, String status);
    List<Appointment> findTop5ByStudent_EmailOrderByAppointmentTimeDesc(String email);

    // Dashboard stats and latest 5 appointments for Instructor
    long countByInstructor_Email(String email);
    long countByInstructor_EmailAndStatus(String email, String status);
    List<Appointment> findTop5ByInstructor_EmailOrderByAppointmentTimeDesc(String email);
}
