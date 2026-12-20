package com.ayatech.academy.repository;

import com.ayatech.academy.document.UserPreference;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

// extends MongoRepository<UserPreference, String>: Connects this interface to MongoDB so we can easily save and update user settings documents.
// Optional<UserPreference>: Safely wraps the result in case a user hasn't saved custom preferences yet, avoiding NullPointerException.

// Repository interface to save and load user settings (theme, page size, email alerts) from MongoDB
public interface UserPreferenceRepository extends MongoRepository<UserPreference, String> {

    // Find saved preferences for a specific user by their email
//    Optional<UserPreference> findByUserEmail(String userEmail);

    // Find the first saved preference document for a user email
    Optional<UserPreference> findFirstByUserEmail(String userEmail);

    // Alias method used across controllers and interceptors
    default Optional<UserPreference> findByUserEmail(String userEmail) {
        return findFirstByUserEmail(userEmail);
    }
}
