package com.ayatech.academy.service;

import com.ayatech.academy.document.UserPreference;
import com.ayatech.academy.entity.*;
import com.ayatech.academy.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

// Service class for managing appointments, cloud weather/email steps, and bulk updates
@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final TrainingServiceRepository serviceRepository;
    private final UserPreferenceRepository preferenceRepository;
    private final CloudService cloudService;
    private final AuditService logService;

    // Constructor injection for repositories, cloud service, and audit service
    public AppointmentService(AppointmentRepository appointmentRepository,
                              UserRepository userRepository,
                              TrainingServiceRepository serviceRepository,
                              UserPreferenceRepository preferenceRepository,
                              CloudService cloudService,
                              AuditService logService) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.preferenceRepository = preferenceRepository;
        this.cloudService = cloudService;
        this.logService = logService;
    }

    // Load appointments filtered by user role (Student, Instructor, or Admin), status, and search keyword
    public Page<Appointment> getAppointmentsForUser(String email, String role, String status, String keyword, Pageable pageable) {
        String filterStatus = (status == null) ? "" : status;
        String filterKeyword = (keyword == null) ? "" : keyword;

        if ("STUDENT".equals(role)) {
            return appointmentRepository.findByStudent_EmailAndStatusContainingIgnoreCaseAndService_TitleContainingIgnoreCase(
                    email, filterStatus, filterKeyword, pageable);
        } else if ("INSTRUCTOR".equals(role)) {
            return appointmentRepository.findByInstructor_EmailAndStatusContainingIgnoreCaseAndService_TitleContainingIgnoreCase(
                    email, filterStatus, filterKeyword, pageable);
        }
        return appointmentRepository.findByStatusContainingIgnoreCaseAndService_TitleContainingIgnoreCase(
                filterStatus, filterKeyword, pageable);
    }

    // Book a new appointment, get live weather info, send email if enabled, and save a log in MongoDB
    @Transactional
    public void bookAppointment(String studentEmail, Long instructorId, Long serviceId, LocalDateTime time, String notes) {
        User student = userRepository.findByEmail(studentEmail).orElseThrow();
        User instructor = userRepository.findById(instructorId).orElseThrow();
        TrainingService service = serviceRepository.findById(serviceId).orElseThrow();

        Appointment appointment = new Appointment();
        appointment.setStudent(student);
        appointment.setInstructor(instructor);
        appointment.setService(service);
        appointment.setAppointmentTime(time);
        appointment.setNotes(notes);
        appointment.setStatus("PENDING");

        // 1. Get weather info from Open-Meteo API
        String weatherInfo = cloudService.fetchWeatherContextForDate(time);
        appointment.setExternalContextInfo(weatherInfo);

        appointmentRepository.save(appointment);

        // 2. Send confirmation email via Brevo API if the student enabled email alerts
        UserPreference pref = preferenceRepository.findByUserEmail(studentEmail).orElse(new UserPreference(studentEmail));
        if (pref.isEmailNotifications()) {
            cloudService.sendAppointmentConfirmationEmail(studentEmail, student.getFullName(), service.getTitle(), time);
        }

        // 3. Record booking action in MongoDB logs
        logService.log(studentEmail, "BOOK_APPOINTMENT", "Booked '" + service.getTitle() + "' with " + instructor.getFullName());
    }

    // Update status or delete multiple selected appointments at once
    @Transactional
    public int executeBulkAction(List<Long> appointmentIds, String bulkAction, String actorEmail) {
        if (appointmentIds == null || appointmentIds.isEmpty()) {
            return 0;
        }
        List<Appointment> targets = appointmentRepository.findAllById(appointmentIds);
        if ("DELETE".equalsIgnoreCase(bulkAction)) {
            appointmentRepository.deleteAll(targets);
        } else {
            for (Appointment app : targets) {
                app.setStatus(bulkAction.toUpperCase());
            }
            appointmentRepository.saveAll(targets);
        }
        logService.log(actorEmail, "BULK_APPOINTMENT_" + bulkAction.toUpperCase(),
                "Applied '" + bulkAction + "' to " + targets.size() + " appointments.");
        return targets.size();
    }
}
