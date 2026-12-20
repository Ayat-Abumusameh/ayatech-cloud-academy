package com.ayatech.academy.service;

import java.time.LocalDateTime;

/* We created CloudService so AppointmentService depends on an interface (abstraction) instead of a concrete class,
     which makes the code cleaner and follows the Dependency Inversion Principle in Spring IoC.
*/
// Interface (abstraction) for external cloud services (Weather API and Email API)
public interface CloudService {
    String fetchWeatherContextForDate(LocalDateTime dateTime);
    boolean sendAppointmentConfirmationEmail(String toEmail, String studentName, String serviceTitle, LocalDateTime time);
}
