package com.library.management.repository;

import com.library.management.model.BookInstance;
import com.library.management.model.BookStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BookInstanceRepository extends JpaRepository<BookInstance, UUID> {
    List<BookInstance> findByStatus(BookStatus status);
}