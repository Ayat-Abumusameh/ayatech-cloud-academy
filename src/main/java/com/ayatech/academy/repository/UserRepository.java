package com.ayatech.academy.repository;

import com.ayatech.academy.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

// extends JpaRepository<User, Long>: Connects this interface to the users table in MySQL and provides built-in methods like save, findAll, and findById.
// Optional<User> findByEmail(String email): Safely returns the user if the email exists in the database, or an empty Optional if it doesn't.

// Repository interface to manage users in MySQL (login lookup, role filtering, and counting)
public interface UserRepository extends JpaRepository<User, Long> {

    // Find a user by email address (used for login and checking duplicate emails)
    Optional<User> findByEmail(String email);

    // Get all users with a specific role (like INSTRUCTOR or STUDENT)
    List<User> findByRole(String role);

    // Count how many users have a specific role
    long countByRole(String role);
}
