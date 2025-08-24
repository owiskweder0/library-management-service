// BorrowerService.java
// The BorrowerService remains unchanged as well.
package com.library.management.service;

import com.library.management.dto.response.BorrowerResponse;
import com.library.management.dto.request.RegisterBorrowerRequest;
import com.library.management.exception.BorrowerAlreadyExistsException;
import com.library.management.exception.ResourceNotFoundException;
import com.library.management.mapper.BorrowerMapper;
import com.library.management.model.Borrower;
import com.library.management.repository.BorrowerRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;
@Service
public class BorrowerService {
    private final BorrowerRepository borrowerRepository;
    private final BorrowerMapper borrowerMapper;

    @Autowired
    public BorrowerService(BorrowerRepository borrowerRepository, BorrowerMapper borrowerMapper) {
        this.borrowerRepository = borrowerRepository;
        this.borrowerMapper = borrowerMapper;
    }

    @Transactional
    public BorrowerResponse registerNewBorrower(RegisterBorrowerRequest registerBorrowerRequest) {
        if (borrowerRepository.findByEmail(registerBorrowerRequest.email()).isPresent()) {
            throw new BorrowerAlreadyExistsException("Borrower with email " + registerBorrowerRequest.email() + " already exists.");
        }
        Borrower borrower = borrowerMapper.toEntity(registerBorrowerRequest);
        return borrowerMapper.toDto(borrowerRepository.save(borrower));
    }

    public BorrowerResponse getBorrowerById(UUID id) {
        Borrower borrower = borrowerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Borrower with ID " + id + " not found."));
        return borrowerMapper.toDto(borrower);
    }
}