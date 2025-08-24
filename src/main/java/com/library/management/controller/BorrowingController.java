package com.library.management.controller;

import com.library.management.dto.request.BorrowRequest;
import com.library.management.dto.response.TransactionResponse;
import com.library.management.service.BorrowingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api")
public class BorrowingController {
    private final BorrowingService borrowingService;
    @Autowired
    public BorrowingController(BorrowingService borrowingService) {
        this.borrowingService = borrowingService;
    }

    @PostMapping("/borrow")
    public ResponseEntity<EntityModel<TransactionResponse>> borrowBook(@Valid @RequestBody BorrowRequest borrowRequest) {
        TransactionResponse transactionResponse = borrowingService.borrowBook(borrowRequest.borrowerId(), borrowRequest.bookInstanceId());
        EntityModel<TransactionResponse> transactionModel = EntityModel.of(transactionResponse,
                linkTo(methodOn(BorrowingController.class).borrowBook(null)).withSelfRel(),
                linkTo(methodOn(BorrowerController.class).getBorrowerById(transactionResponse.borrowerId())).withRel("borrower"),
                linkTo(methodOn(BookController.class).getBookInstanceById(transactionResponse.bookInstanceId())).withRel("book-instance"));
        return ResponseEntity.ok(transactionModel);
    }

    @PostMapping("/return/{bookInstanceId}")
    public ResponseEntity<EntityModel<TransactionResponse>> returnBook(@Valid @RequestBody BorrowRequest borrowRequest) {
        TransactionResponse transactionResponse = borrowingService.returnBook(borrowRequest);
        EntityModel<TransactionResponse> transactionModel = EntityModel.of(transactionResponse,
                linkTo(methodOn(BorrowingController.class).returnBook(null)).withSelfRel(),
                linkTo(methodOn(BorrowerController.class).getBorrowerById(transactionResponse.borrowerId())).withRel("borrower"),
                linkTo(methodOn(BookController.class).getBookInstanceById(transactionResponse.bookInstanceId())).withRel("book-instance"));
        return ResponseEntity.ok(transactionModel);
    }
}