package com.ayatech.academy.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "instructor_id", nullable = false)
    private User instructor;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "service_id", nullable = false)
    private TrainingService service;

    @NotNull(message = "Appointment date and time are required")
    private LocalDateTime appointmentTime;

    // Status: PENDING, CONFIRMED, COMPLETED, CANCELLED
    private String status = "PENDING";

    private String notes;

    // External cloud API info (e.g., holiday or weather check)
    private String externalContextInfo;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public User getInstructor() { return instructor; }
    public void setInstructor(User instructor) { this.instructor = instructor; }
    public TrainingService getService() { return service; }
    public void setService(TrainingService service) { this.service = service; }
    public LocalDateTime getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(LocalDateTime appointmentTime) { this.appointmentTime = appointmentTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getExternalContextInfo() { return externalContextInfo; }
    public void setExternalContextInfo(String externalContextInfo) { this.externalContextInfo = externalContextInfo; }
}
