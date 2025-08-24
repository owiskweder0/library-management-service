package com.library.management.service;

import com.library.management.dto.response.BorrowerResponse;
import com.library.management.dto.request.RegisterBorrowerRequest;
import com.library.management.exception.BorrowerAlreadyExistsException;
import com.library.management.exception.ResourceNotFoundException;
import com.library.management.mapper.BorrowerMapper;
import com.library.management.model.Borrower;
import com.library.management.repository.BorrowerRepository;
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
class BorrowerServiceTest {

    @Mock
    private BorrowerRepository borrowerRepository;

    @Mock
    private BorrowerMapper borrowerMapper;

    @InjectMocks
    private BorrowerService borrowerService;

    private UUID borrowerId;
    private Borrower borrower;
    private BorrowerResponse borrowerResponse;
    private RegisterBorrowerRequest registerBorrowerRequest;

    @BeforeEach
    void setUp() {
        borrowerId = UUID.randomUUID();
        borrower = new Borrower();
        borrower.setId(borrowerId);
        borrower.setFirstName("John");
        borrower.setLastName("Doe");
        borrower.setEmail("john.doe@example.com");

        borrowerResponse = new BorrowerResponse(
                borrowerId, "John", "Doe", "john.doe@example.com"
        );

        registerBorrowerRequest = new RegisterBorrowerRequest(
                "John", "Doe", "john.doe@example.com"
        );
    }

    @Test
    void testRegisterNewBorrower_Success() {
        // Given
        when(borrowerRepository.findByEmail(registerBorrowerRequest.email())).thenReturn(Optional.empty());
        when(borrowerMapper.toEntity(registerBorrowerRequest)).thenReturn(borrower);
        when(borrowerRepository.save(borrower)).thenReturn(borrower);
        when(borrowerMapper.toDto(borrower)).thenReturn(borrowerResponse);

        // When
        BorrowerResponse result = borrowerService.registerNewBorrower(registerBorrowerRequest);

        // Then
        assertNotNull(result);
        assertEquals(borrowerResponse, result);
        verify(borrowerRepository, times(1)).findByEmail(registerBorrowerRequest.email());
        verify(borrowerRepository, times(1)).save(borrower);
        verify(borrowerMapper, times(1)).toEntity(registerBorrowerRequest);
        verify(borrowerMapper, times(1)).toDto(borrower);
    }

    @Test
    void testRegisterNewBorrower_EmailAlreadyExists_ThrowsException() {
        // Given
        when(borrowerRepository.findByEmail(registerBorrowerRequest.email())).thenReturn(Optional.of(borrower));

        // When & Then
        Exception exception = assertThrows(BorrowerAlreadyExistsException.class, () -> {
            borrowerService.registerNewBorrower(registerBorrowerRequest);
        });
        assertEquals("Borrower with email john.doe@example.com already exists.", exception.getMessage());
        verify(borrowerRepository, times(1)).findByEmail(registerBorrowerRequest.email());
        verify(borrowerRepository, never()).save(any(Borrower.class));
    }

    @Test
    void testGetBorrowerById_Found() {
        // Given
        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.of(borrower));
        when(borrowerMapper.toDto(borrower)).thenReturn(borrowerResponse);

        // When
        BorrowerResponse result = borrowerService.getBorrowerById(borrowerId);

        // Then
        assertNotNull(result);
        assertEquals(borrowerResponse, result);
        verify(borrowerRepository, times(1)).findById(borrowerId);
        verify(borrowerMapper, times(1)).toDto(borrower);
    }

    @Test
    void testGetBorrowerById_NotFound_ThrowsException() {
        // Given
        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.empty());

        // When & Then
        Exception exception = assertThrows(ResourceNotFoundException.class, () -> {
            borrowerService.getBorrowerById(borrowerId);
        });
        assertEquals("Borrower with ID " + borrowerId + " not found.", exception.getMessage());
        verify(borrowerRepository, times(1)).findById(borrowerId);
        verify(borrowerMapper, never()).toDto(any(Borrower.class));
    }
}