package com.library.management.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.management.dto.request.BorrowRequest;
import com.library.management.dto.response.TransactionResponse;
import com.library.management.exception.BookAlreadyBorrowedException;
import com.library.management.exception.BookNotCurrentlyBorrowedException;
import com.library.management.exception.TransactionMismatchException;
import com.library.management.service.BorrowingService;
import com.library.management.model.BookStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BorrowingController.class)
@ExtendWith(SpringExtension.class)
class BorrowingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BorrowingService borrowingService;

    private ObjectMapper objectMapper;
    private BorrowRequest borrowRequest;
    private TransactionResponse transactionResponse;
    private UUID borrowerId;
    private UUID bookInstanceId;

    @TestConfiguration
    static class TestConfig {
        @Bean
        public BorrowingService borrowingService() {
            return Mockito.mock(BorrowingService.class);
        }
    }

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        borrowerId = UUID.randomUUID();
        bookInstanceId = UUID.randomUUID();
        borrowRequest = new BorrowRequest(borrowerId, bookInstanceId);
        transactionResponse = new TransactionResponse(UUID.randomUUID(), borrowerId, bookInstanceId, BookStatus.BORROWED);
    }

    @Test
    void testBorrowBook_Success() throws Exception {
        when(borrowingService.borrowBook(any(UUID.class), any(UUID.class))).thenReturn(transactionResponse);
        mockMvc.perform(post("/api/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(borrowRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(BookStatus.BORROWED.toString()));
    }

    @Test
    void testBorrowBook_BookAlreadyBorrowedException() throws Exception {
        when(borrowingService.borrowBook(any(UUID.class), any(UUID.class)))
                .thenThrow(new BookAlreadyBorrowedException("Book is already borrowed."));
        mockMvc.perform(post("/api/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(borrowRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Book is already borrowed."));
    }

    @Test
    void testReturnBook_Success() throws Exception {
        TransactionResponse returnTransactionResponse = new TransactionResponse(UUID.randomUUID(), borrowerId, bookInstanceId, BookStatus.AVAILABLE);
        when(borrowingService.returnBook(any(BorrowRequest.class))).thenReturn(returnTransactionResponse);
        mockMvc.perform(post("/api/return/{bookInstanceId}", bookInstanceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(borrowRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(BookStatus.AVAILABLE.toString()));
    }

    @Test
    void testReturnBook_BookNotCurrentlyBorrowedException() throws Exception {
        when(borrowingService.returnBook(any(BorrowRequest.class)))
                .thenThrow(new BookNotCurrentlyBorrowedException("Book is not currently borrowed."));
        mockMvc.perform(post("/api/return/{bookInstanceId}", bookInstanceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(borrowRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Book is not currently borrowed."));
    }

    @Test
    void testReturnBook_TransactionMismatchException() throws Exception {
        when(borrowingService.returnBook(any(BorrowRequest.class)))
                .thenThrow(new TransactionMismatchException("The book is borrowed but not tied to this user."));
        mockMvc.perform(post("/api/return/{bookInstanceId}", bookInstanceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(borrowRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("The book is borrowed but not tied to this user."));
    }
}