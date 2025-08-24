package com.library.management.controller;

import com.library.management.dto.response.BookInstanceResponse;
import com.library.management.dto.request.RegisterBookRequest;
import com.library.management.exception.ResourceNotFoundException;
import com.library.management.service.BookService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.library.management.model.BookStatus;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

// BookController.java
@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService bookService;
    @Autowired
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }
    @PostMapping
    public ResponseEntity<EntityModel<BookInstanceResponse>> registerNewBook(@Valid @RequestBody RegisterBookRequest bookDefinition) {
        BookInstanceResponse bookInstanceResponse = bookService.registerNewBook(bookDefinition);
        EntityModel<BookInstanceResponse> bookInstanceModel = EntityModel.of(bookInstanceResponse,
                linkTo(methodOn(BookController.class).getBookInstanceById(bookInstanceResponse.id())).withSelfRel(),
                linkTo(methodOn(BookController.class).getAllBooks()).withRel("all-books"));
        return new ResponseEntity<>(bookInstanceModel, HttpStatus.CREATED);
    }
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<BookInstanceResponse>>> getAllBooks() {
        List<EntityModel<BookInstanceResponse>> BookInstanceResponse = bookService.getAllBooks().stream()
                .map(instance -> EntityModel.of(instance,
                        linkTo(methodOn(BookController.class).getBookInstanceById(instance.id())).withSelfRel()))
                .collect(Collectors.toList());
        CollectionModel<EntityModel<BookInstanceResponse>> collectionModel = CollectionModel.of(BookInstanceResponse,
                linkTo(methodOn(BookController.class).getAllBooks()).withSelfRel());
        return ResponseEntity.ok(collectionModel);
    }
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<BookInstanceResponse>> getBookInstanceById(@PathVariable UUID id) {
        BookInstanceResponse bookInstanceResponse = bookService.getBookInstanceById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book instance with ID " + id + " not found."));
        EntityModel<BookInstanceResponse> bookInstanceModel = EntityModel.of(bookInstanceResponse,
                linkTo(methodOn(BookController.class).getBookInstanceById(id)).withSelfRel());
        if (bookInstanceResponse.status() == BookStatus.AVAILABLE) {
            bookInstanceModel.add(linkTo(methodOn(BorrowingController.class).borrowBook(null)).withRel("borrow"));
        } else if (bookInstanceResponse.status() == BookStatus.BORROWED) {
            bookInstanceModel.add(linkTo(methodOn(BorrowingController.class).returnBook(null)).withRel("return"));
        }
        return ResponseEntity.ok(bookInstanceModel);
    }
}
