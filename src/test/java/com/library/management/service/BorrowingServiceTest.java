package com.library.management.service;

import com.library.management.dto.request.BorrowRequest;
import com.library.management.dto.response.TransactionResponse;
import com.library.management.exception.*;
import com.library.management.mapper.TransactionMapper;
import com.library.management.model.*;
import com.library.management.repository.BookInstanceRepository;
import com.library.management.repository.BorrowerRepository;
import com.library.management.repository.CustomLockRepository;
import com.library.management.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowingServiceTest {

    @Mock
    private BookInstanceRepository bookInstanceRepository;
    @Mock
    private BorrowerRepository borrowerRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private CustomLockRepository customLockRepository;
    @Mock
    private TransactionMapper transactionMapper;

    @InjectMocks
    private BorrowingService borrowingService;

    private UUID borrowerId;
    private UUID bookInstanceId;
    private Borrower borrower;
    private BookInstance bookInstance;
    private Transaction transaction;
    private TransactionResponse transactionResponse;
    private BorrowRequest borrowRequest;

    @BeforeEach
    void setUp() {
        borrowerId = UUID.randomUUID();
        bookInstanceId = UUID.randomUUID();

        borrower = new Borrower();
        borrower.setId(borrowerId);
        borrower.setEmail("test@example.com");

        bookInstance = new BookInstance();
        bookInstance.setId(bookInstanceId);
        bookInstance.setStatus(BookStatus.AVAILABLE);
        bookInstance.setBookDefinition(new BookDefinition());

        transaction = new Transaction();
        transaction.setId(UUID.randomUUID());
        transaction.setBookInstance(bookInstance);
        transaction.setBorrower(borrower);
        transaction.setStatus(BookStatus.BORROWED);

        transactionResponse = new TransactionResponse(
                transaction.getId(),
                borrowerId,
                bookInstanceId,
                BookStatus.BORROWED
        );

        borrowRequest = new BorrowRequest(borrowerId, bookInstanceId);
    }

    // --- Tests for borrowBook method ---

    @Test
    void testBorrowBook_Success() {
        // Given
        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.of(borrower));
        when(bookInstanceRepository.findById(bookInstanceId)).thenReturn(Optional.of(bookInstance));
        when(bookInstanceRepository.save(any(BookInstance.class))).thenReturn(bookInstance);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(transactionMapper.toDto(any(Transaction.class))).thenReturn(transactionResponse);

        // When
        TransactionResponse result = borrowingService.borrowBook(borrowerId, bookInstanceId);

        // Then
        assertNotNull(result);
        assertEquals(transactionResponse, result);
        verify(customLockRepository, times(1)).acquireLock(bookInstanceId);
        verify(bookInstanceRepository, times(1)).save(any(BookInstance.class));
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void testBorrowBook_BorrowerNotFound_ThrowsException() {
        // Given
        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> borrowingService.borrowBook(borrowerId, bookInstanceId));
        verify(customLockRepository, times(1)).acquireLock(bookInstanceId);
        verify(bookInstanceRepository, never()).findById(any());
        verify(bookInstanceRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void testBorrowBook_BookInstanceNotFound_ThrowsException() {
        // Given
        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.of(borrower));
        when(bookInstanceRepository.findById(bookInstanceId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> borrowingService.borrowBook(borrowerId, bookInstanceId));
        verify(customLockRepository, times(1)).acquireLock(bookInstanceId);
        verify(bookInstanceRepository, times(1)).findById(bookInstanceId);
        verify(bookInstanceRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void testBorrowBook_AlreadyBorrowed_ThrowsException() {
        // Given
        bookInstance.setStatus(BookStatus.BORROWED);
        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.of(borrower));
        when(bookInstanceRepository.findById(bookInstanceId)).thenReturn(Optional.of(bookInstance));

        // When & Then
        assertThrows(BookAlreadyBorrowedException.class, () -> borrowingService.borrowBook(borrowerId, bookInstanceId));
        verify(customLockRepository, times(1)).acquireLock(bookInstanceId);
        verify(bookInstanceRepository, times(1)).findById(bookInstanceId);
        verify(bookInstanceRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    // --- Tests for returnBook method ---

    @Test
    void testReturnBook_Success() {
        // Given
        bookInstance.setStatus(BookStatus.BORROWED);
        transaction.setStatus(BookStatus.BORROWED);
        Transaction returnTransaction = new Transaction();
        returnTransaction.setId(UUID.randomUUID());
        returnTransaction.setStatus(BookStatus.AVAILABLE);
        returnTransaction.setBookInstance(bookInstance);
        returnTransaction.setBorrower(borrower);
        TransactionResponse returnTransactionResponse = new TransactionResponse(
                returnTransaction.getId(), borrowerId, bookInstanceId, BookStatus.AVAILABLE
        );

        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.of(borrower));
        when(bookInstanceRepository.findById(bookInstanceId)).thenReturn(Optional.of(bookInstance));
        when(transactionRepository.findFirst1ByBookInstanceAndBorrowerOrderByCreatedAtDesc(bookInstance, borrower))
                .thenReturn(Optional.of(transaction));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(returnTransaction);
        when(bookInstanceRepository.save(any(BookInstance.class))).thenReturn(bookInstance);
        when(transactionMapper.toDto(any(Transaction.class))).thenReturn(returnTransactionResponse);

        // When
        TransactionResponse result = borrowingService.returnBook(borrowRequest);

        // Then
        assertNotNull(result);
        assertEquals(BookStatus.AVAILABLE, result.status());
        verify(customLockRepository, times(1)).acquireLock(bookInstanceId);
        verify(bookInstanceRepository, times(1)).save(any(BookInstance.class));
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void testReturnBook_BorrowerNotFound_ThrowsException() {
        // Given
        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> borrowingService.returnBook(borrowRequest));
        verify(customLockRepository, times(1)).acquireLock(bookInstanceId);
        verify(bookInstanceRepository, never()).findById(any());
        verify(bookInstanceRepository, never()).save(any());
    }

    @Test
    void testReturnBook_BookInstanceNotFound_ThrowsException() {
        // Given
        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.of(borrower));
        when(bookInstanceRepository.findById(bookInstanceId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> borrowingService.returnBook(borrowRequest));
        verify(customLockRepository, times(1)).acquireLock(bookInstanceId);
        verify(bookInstanceRepository, times(1)).findById(bookInstanceId);
        verify(bookInstanceRepository, never()).save(any());
    }

    @Test
    void testReturnBook_BookNotBorrowed_ThrowsException() {
        // Given
        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.of(borrower));
        when(bookInstanceRepository.findById(bookInstanceId)).thenReturn(Optional.of(bookInstance));

        // When & Then
        assertThrows(BookNotCurrentlyBorrowedException.class, () -> borrowingService.returnBook(borrowRequest));
        verify(customLockRepository, times(1)).acquireLock(bookInstanceId);
        verify(bookInstanceRepository, times(1)).findById(bookInstanceId);
        verify(bookInstanceRepository, never()).save(any());
    }

    @Test
    void testReturnBook_NoActiveTransaction_ThrowsException() {
        // Given
        bookInstance.setStatus(BookStatus.BORROWED);
        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.of(borrower));
        when(bookInstanceRepository.findById(bookInstanceId)).thenReturn(Optional.of(bookInstance));
        when(transactionRepository.findFirst1ByBookInstanceAndBorrowerOrderByCreatedAtDesc(bookInstance, borrower))
                .thenReturn(Optional.empty());

        // When & Then
        assertThrows(TransactionNotFoundException.class, () -> borrowingService.returnBook(borrowRequest));
        verify(customLockRepository, times(1)).acquireLock(bookInstanceId);
        verify(bookInstanceRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void testReturnBook_TransactionNotTiedToUser_ThrowsException() {
        // Given
        bookInstance.setStatus(BookStatus.BORROWED);
        transaction.setStatus(BookStatus.AVAILABLE); // Status is not BORROWED
        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.of(borrower));
        when(bookInstanceRepository.findById(bookInstanceId)).thenReturn(Optional.of(bookInstance));
        when(transactionRepository.findFirst1ByBookInstanceAndBorrowerOrderByCreatedAtDesc(bookInstance, borrower))
                .thenReturn(Optional.of(transaction));

        // When & Then
        assertThrows(TransactionMismatchException.class, () -> borrowingService.returnBook(borrowRequest));
        verify(customLockRepository, times(1)).acquireLock(bookInstanceId);
        verify(bookInstanceRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }
}