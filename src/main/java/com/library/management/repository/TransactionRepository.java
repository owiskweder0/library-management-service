package com.library.management.repository;

import com.library.management.model.BookInstance;
import com.library.management.model.BookStatus;
import com.library.management.model.Borrower;
import com.library.management.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    Optional<Transaction> findFirst1ByBookInstanceAndBorrowerOrderByCreatedAtDesc(BookInstance bookInstance, Borrower borrower);
}