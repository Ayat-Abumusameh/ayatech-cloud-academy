package com.ayatech.academy.service;

import com.ayatech.academy.document.ActivityLog;
import com.ayatech.academy.repository.ActivityLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

// Service class that saves and searches user activity logs in MongoDB
@Service
public class ActivityLogService implements AuditService {

    private final ActivityLogRepository logRepository;

    // Constructor injection for ActivityLogRepository
    public ActivityLogService(ActivityLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    // Save a new activity log document in MongoDB
    @Override
    public void log(String actorEmail, String action, String details) {
        logRepository.save(new ActivityLog(actorEmail, action, details));
    }

    // Search logs by action keyword with pagination
    public Page<ActivityLog> searchLogs(String action, Pageable pageable) {
        return logRepository.findByActionContainingIgnoreCaseOrderByTimestampDesc(
                action == null ? "" : action, pageable);
    }
}
