package com.ayatech.academy.repository;

import com.ayatech.academy.entity.TrainingService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

// extends JpaRepository<TrainingService, Long>: Gives us standard database methods (save, findAll, findById, deleteById) for the training_services table.
// Spring Data automatically generates the SQL query to search by both course title and category at the same time with sorting and pagination (Pageable).

// Repository interface to manage training courses in MySQL (CRUD, search, filter, and pagination)
public interface TrainingServiceRepository extends JpaRepository<TrainingService, Long> {

    // Search courses by title and filter by category (ignoring uppercase/lowercase) with pagination
    Page<TrainingService> findByTitleContainingIgnoreCaseAndCategoryContainingIgnoreCase(
            String title, String category, Pageable pageable);
}
