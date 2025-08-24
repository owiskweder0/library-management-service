package com.library.management.model;

import jakarta.persistence.*;

import java.util.UUID;

/**
 * Represents a physical instance or copy of a book.
 * This class maps to the 'book_instance' table.
 * It has a ManyToOne relationship with BookDefinition.
 */
@Entity
@Table(name = "book_instance", indexes = @Index(columnList = "isbn", name = "idx_book_instance_isbn"))
public class BookInstance {

    @Id
    @Column(name = "id")
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "isbn", referencedColumnName = "isbn")
    private BookDefinition bookDefinition;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.ORDINAL)
    private BookStatus status;

    public BookInstance() {
        this.id = UUID.randomUUID();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID uuid) {
        this.id = uuid;
    }

    public BookDefinition getBookDefinition() {
        return bookDefinition;
    }

    public void setBookDefinition(BookDefinition bookDefinition) {
        this.bookDefinition = bookDefinition;
        this.status = BookStatus.AVAILABLE;
    }

    public BookStatus getStatus() {
        return status;
    }

    public void setStatus(BookStatus status) {
        this.status = status;
    }
}
