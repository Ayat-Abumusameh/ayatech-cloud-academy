package com.ayatech.academy.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

// MongoDB document class for storing system activity logs (NoSQL)
@Document(collection = "activity_logs")
public class ActivityLog {

    @Id
    private String id;
    private String actorEmail;
    private String action;
    private String details;
    private LocalDateTime timestamp = LocalDateTime.now();

    // Default empty constructor required by Spring Data MongoDB
    public ActivityLog() {}

    // Constructor to quickly create a new log entry with current time
    public ActivityLog(String actorEmail, String action, String details) {
        this.actorEmail = actorEmail;
        this.action = action;
        this.details = details;
        this.timestamp = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getActorEmail() { return actorEmail; }
    public void setActorEmail(String actorEmail) { this.actorEmail = actorEmail; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
