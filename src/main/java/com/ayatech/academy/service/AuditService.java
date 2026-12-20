package com.ayatech.academy.service;

/* We created this AuditService interface so our controllers and services depend on an abstraction (interface)
    instead of a concrete class (ActivityLogService), following the Dependency Inversion Principle in Spring IoC.
*/

// Interface (abstraction) for logging user actions in the system
public interface AuditService {
    void log(String actorEmail, String action, String details);
}
