package com.ayatech.academy.config;

import com.ayatech.academy.document.ActivityLog;
import com.ayatech.academy.document.UserPreference;
import com.ayatech.academy.entity.*;
import com.ayatech.academy.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

// Runs automatically when the app starts to add default data if tables are empty
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TrainingServiceRepository serviceRepository;
    private final AppointmentRepository appointmentRepository;
    private final InvoiceRepository invoiceRepository;
    private final ActivityLogRepository logRepository;
    private final UserPreferenceRepository preferenceRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection for repositories and password encoder
    public DataInitializer(UserRepository userRepository,
                           TrainingServiceRepository serviceRepository,
                           AppointmentRepository appointmentRepository,
                           InvoiceRepository invoiceRepository,
                           ActivityLogRepository logRepository,
                           UserPreferenceRepository preferenceRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.appointmentRepository = appointmentRepository;
        this.invoiceRepository = invoiceRepository;
        this.logRepository = logRepository;
        this.preferenceRepository = preferenceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Add default users, courses, appointment, and invoice on first run
    @Override
    public void run(String... args) {
        // 1. Add default users and preferences if users table is empty
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setFullName("CEO. Ayat");
            admin.setEmail("adminAyat@ayatech.com");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setRole("ADMIN");
            userRepository.save(admin);

            User instructor = new User();
            instructor.setFullName("Eng. Salah Yousef");
            instructor.setEmail("instructorSalah@ayatech.com");
            instructor.setPassword(passwordEncoder.encode("123456"));
            instructor.setRole("INSTRUCTOR");
            userRepository.save(instructor);

            User student = new User();
            student.setFullName("Huda Yousef");
            student.setEmail("studentHuda@ayatech.com");
            student.setPassword(passwordEncoder.encode("123456"));
            student.setRole("STUDENT");
            userRepository.save(student);

            // Save default user preferences in MongoDB only if collection is empty
            if (preferenceRepository.count() == 0) {
                preferenceRepository.save(new UserPreference("adminAyat@ayatech.com"));
                preferenceRepository.save(new UserPreference("instructorSalah@ayatech.com"));
                preferenceRepository.save(new UserPreference("studentHuda@ayatech.com"));
            }

            // Save first log message in MongoDB
            logRepository.save(new ActivityLog("SYSTEM", "INIT", "Default accounts and sample data added."));
        }

        // 2. Add default courses if training_services table is empty
        if (serviceRepository.count() == 0) {
            TrainingService s1 = new TrainingService();
            s1.setTitle("Java & Spring Boot Course");
            s1.setCategory("Backend");
            s1.setDescription("Learn how to build web apps using Java and Spring Boot.");
            s1.setPrice(50.0);
            s1.setDurationMinutes(90);
            serviceRepository.save(s1);

            TrainingService s2 = new TrainingService();
            s2.setTitle("Graduation Project Help");
            s2.setCategory("Mentorship");
            s2.setDescription("One-on-one session to review your project code and database.");
            s2.setPrice(25.0);
            s2.setDurationMinutes(60);
            serviceRepository.save(s2);

            TrainingService s3 = new TrainingService();
            s3.setTitle("Cloud & Docker Basics");
            s3.setCategory("Cloud");
            s3.setDescription("Learn how to package your app with Docker and deploy it online.");
            s3.setPrice(40.0);
            s3.setDurationMinutes(120);
            serviceRepository.save(s3);

            // Add one sample appointment and invoice if their tables are empty
            User student = userRepository.findByEmail("studentHuda@ayatech.com").orElse(null);
            User instructor = userRepository.findByEmail("instructorSalah@ayatech.com").orElse(null);

            if (student != null && instructor != null && appointmentRepository.count() == 0) {
                Appointment app1 = new Appointment();
                app1.setStudent(student);
                app1.setInstructor(instructor);
                app1.setService(s2);
                app1.setAppointmentTime(LocalDateTime.now().plusDays(2).withHour(11).withMinute(0));
                app1.setStatus("CONFIRMED");
                app1.setNotes("Checking database tables and pages.");
                app1.setExternalContextInfo("Clear Sky (22°C) - Good for session");
                appointmentRepository.save(app1);
            }

            if (student != null && invoiceRepository.count() == 0) {
                Invoice inv1 = new Invoice();
                inv1.setStudent(student);
                inv1.setServiceNames("Graduation Project Help");
                inv1.setSubtotal(25.0);
                inv1.setDiscountPercent(20.0);
                inv1.setTaxAmount(2.0);
                inv1.setTotalAmount(22.0);
                invoiceRepository.save(inv1);
            }
        }
    }
}
