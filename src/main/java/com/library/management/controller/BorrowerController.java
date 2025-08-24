package com.library.management.controller;

import com.library.management.dto.response.BorrowerResponse;
import com.library.management.dto.request.RegisterBorrowerRequest;
import com.library.management.service.BorrowerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/borrowers")
public class BorrowerController {
    private final BorrowerService borrowerService;
    @Autowired
    public BorrowerController(BorrowerService borrowerService) {
        this.borrowerService = borrowerService;
    }
    @PostMapping
    public ResponseEntity<EntityModel<BorrowerResponse>> registerNewBorrower(@Valid @RequestBody RegisterBorrowerRequest borrower) {
        BorrowerResponse borrowerResponse = borrowerService.registerNewBorrower(borrower);
        EntityModel<BorrowerResponse> borrowerModel = EntityModel.of(borrowerResponse,
                linkTo(methodOn(BorrowerController.class).getBorrowerById(borrowerResponse.id())).withSelfRel());
        return new ResponseEntity<>(borrowerModel, HttpStatus.CREATED);
    }
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<BorrowerResponse>> getBorrowerById(@PathVariable UUID id) {
        BorrowerResponse borrowerById = borrowerService.getBorrowerById(id);
        EntityModel<BorrowerResponse> borrowerModel = EntityModel.of(borrowerById,
                linkTo(methodOn(BorrowerController.class).getBorrowerById(id)).withSelfRel(),
                linkTo(methodOn(BorrowingController.class).borrowBook(null)).withRel("borrow-book"));
        return ResponseEntity.ok(borrowerModel);
    }
}
