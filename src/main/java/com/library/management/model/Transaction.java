package com.library.management.model;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Represents a borrowing transaction.
 * This class maps to the 'borrowing_transaction' table.
 * It links a Borrower to a specific BookInstance.
 */
@Entity
@Table(name = "transaction")
public class Transaction {

    @Id
    @Column(name = "id")
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "borrower_id", referencedColumnName = "id")
    private Borrower borrower;

    @ManyToOne
    @JoinColumn(name = "book_instance_id", referencedColumnName = "id")
    private BookInstance bookInstance;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.ORDINAL)
    private BookStatus status;

    @Column(name = "created_at")
    @CreatedDate
    private ZonedDateTime createdAt;

    public Transaction() {
        this.id = UUID.randomUUID();
        this.createdAt = ZonedDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID uuid) {
        this.id = uuid;
    }

    public Borrower getBorrower() {
        return borrower;
    }

    public void setBorrower(Borrower borrower) {
        this.borrower = borrower;
    }

    public BookInstance getBookInstance() {
        return bookInstance;
    }

    public void setBookInstance(BookInstance bookInstance) {
        this.bookInstance = bookInstance;
    }

    public BookStatus getStatus() {
        return status;
    }

    public void setStatus(BookStatus status) {
        this.status = status;
    }

    public ZonedDateTime getCreatedAt() {
        return createdAt;
    }
}