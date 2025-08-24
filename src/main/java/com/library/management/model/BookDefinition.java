package com.library.management.model;

import jakarta.persistence.*;

import java.util.Objects;

/**
 * Represents the definition of a Book.
 * This class maps to the 'book_definition' table.
 */
@Entity
@Table(name = "book_definition", uniqueConstraints = @UniqueConstraint(columnNames = {"author", "title", "isbn"}))
public class BookDefinition {

    @Id
    @Column(name = "isbn", length = 13, unique = true)
    private String isbn;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "author", nullable = false)
    private String author;

    public BookDefinition() {}

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

}
