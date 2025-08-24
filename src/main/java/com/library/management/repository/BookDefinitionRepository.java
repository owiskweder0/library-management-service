package com.library.management.repository;

import com.library.management.model.BookDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookDefinitionRepository extends JpaRepository<BookDefinition, String> {
    Optional<BookDefinition> findByIsbn(String isbn);
}