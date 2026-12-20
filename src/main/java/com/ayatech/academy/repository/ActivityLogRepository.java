package com.ayatech.academy.repository;

import com.ayatech.academy.document.ActivityLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

// extends MongoRepository<ActivityLog, String>: Gives us ready-made MongoDB methods (like save, findAll, count) without writing any database queries manually.
// Spring Data automatically understands the method name findByActionContainingIgnoreCaseOrderByTimestampDesc and turns it into a MongoDB search query with pagination (Pageable).

// Repository interface to save, search, and paginate activity logs in MongoDB
public interface ActivityLogRepository extends MongoRepository<ActivityLog, String> {
    // Search logs by action name (ignoring uppercase/lowercase) and sort by newest first
    Page<ActivityLog> findByActionContainingIgnoreCaseOrderByTimestampDesc(String action, Pageable pageable);
}
