package com.ayatech.academy.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

// MongoDB document class for storing each user's custom settings (NoSQL)
@Document(collection = "user_preferences")
public class UserPreference {

    @Id
    private String id;
    private String userEmail;
    private String theme = "light"; // Interface theme: light or dark
    private int pageSize = 5; // Number of rows per table page: 5, 10, or 20
    private boolean emailNotifications = true; // Send booking email alerts or not

    // Default empty constructor required by Spring Data MongoDB
    public UserPreference() {}

    // Constructor to create default settings for a user email
    public UserPreference(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public boolean isEmailNotifications() { return emailNotifications; }
    public void setEmailNotifications(boolean emailNotifications) { this.emailNotifications = emailNotifications; }
}
