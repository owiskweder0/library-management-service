package com.library.management.service;

import com.library.management.dto.request.BorrowRequest;
import com.library.management.dto.response.TransactionResponse;
import com.library.management.exception.*;
import com.library.management.mapper.TransactionMapper;
import com.library.management.model.*;
import com.library.management.repository.CustomLockRepository;
import com.library.management.repository.BookInstanceRepository;
import com.library.management.repository.BorrowerRepository;
import com.library.management.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class BorrowingService {
    private final BookInstanceRepository bookInstanceRepository;
    private final BorrowerRepository borrowerRepository;
    private final TransactionRepository transactionRepository;
    private final CustomLockRepository customLockRepository;
    private final TransactionMapper transactionMapper;

    @Autowired
    public BorrowingService(BookInstanceRepository bookInstanceRepository, BorrowerRepository borrowerRepository,
                            TransactionRepository transactionRepository, CustomLockRepository customLockRepository, TransactionMapper transactionMapper) {
        this.bookInstanceRepository = bookInstanceRepository;
        this.borrowerRepository = borrowerRepository;
        this.transactionRepository = transactionRepository;
        this.customLockRepository = customLockRepository;
        this.transactionMapper = transactionMapper;
    }

    @Transactional
    public TransactionResponse borrowBook(UUID borrowerId, UUID bookInstanceId) {
        customLockRepository.acquireLock(bookInstanceId);

        Borrower borrower = borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrower not found."));

        BookInstance bookInstance = bookInstanceRepository.findById(bookInstanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Book instance not found."));

        if (bookInstance.getStatus() == BookStatus.BORROWED) {
            throw new BookAlreadyBorrowedException("Book is already borrowed.");
        }

        bookInstance.setStatus(BookStatus.BORROWED);
        bookInstanceRepository.save(bookInstance);

        Transaction transaction = new Transaction();
        transaction.setBorrower(borrower);
        transaction.setBookInstance(bookInstance);
        transaction.setStatus(BookStatus.BORROWED);
        Transaction savedTransaction = transactionRepository.save(transaction);

        return transactionMapper.toDto(savedTransaction);
    }

    @Transactional
    public TransactionResponse returnBook(BorrowRequest borrowRequest) {
        customLockRepository.acquireLock(borrowRequest.bookInstanceId());
        Borrower borrower = borrowerRepository.findById(borrowRequest.borrowerId())
                .orElseThrow(() -> new ResourceNotFoundException("borrower not found."));

        BookInstance bookInstance = bookInstanceRepository.findById(borrowRequest.bookInstanceId())
                .orElseThrow(() -> new ResourceNotFoundException("Book instance not found."));

        if (bookInstance.getStatus() == BookStatus.AVAILABLE) {
            throw new BookNotCurrentlyBorrowedException("Book is not currently borrowed.");
        }

        Transaction transaction = transactionRepository.findFirst1ByBookInstanceAndBorrowerOrderByCreatedAtDesc(bookInstance, borrower)
                .orElseThrow(() -> new TransactionNotFoundException("No active borrowing transaction found for this book."));
        if (!transaction.getStatus().equals(BookStatus.BORROWED)){
            throw new TransactionMismatchException("The book is borrowed but not tied to this user.");
        }

        Transaction returnBookTransaction = new Transaction();
        returnBookTransaction.setBookInstance(bookInstance);
        returnBookTransaction.setBorrower(borrower);
        returnBookTransaction.setStatus(BookStatus.AVAILABLE);
        transactionRepository.save(returnBookTransaction);

        bookInstance.setStatus(BookStatus.AVAILABLE);
        bookInstanceRepository.save(bookInstance);

        return transactionMapper.toDto(returnBookTransaction);
    }
}