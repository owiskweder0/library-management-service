package com.library.management.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.management.dto.response.BorrowerResponse;
import com.library.management.dto.request.RegisterBorrowerRequest;
import com.library.management.exception.BorrowerAlreadyExistsException;
import com.library.management.exception.ResourceNotFoundException;
import com.library.management.service.BorrowerService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BorrowerController.class)
@ExtendWith(SpringExtension.class)
class BorrowerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BorrowerService borrowerService;

    private ObjectMapper objectMapper;
    private RegisterBorrowerRequest registerBorrowerRequest;
    private BorrowerResponse borrowerResponse;

    @TestConfiguration
    static class TestConfig {
        @Bean
        public BorrowerService borrowerService() {
            return Mockito.mock(BorrowerService.class);
        }
    }

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        registerBorrowerRequest = new RegisterBorrowerRequest("John", "Doe", "john.doe@example.com");
        borrowerResponse = new BorrowerResponse(
                UUID.randomUUID(), "John", "Doe", "john.doe@example.com"
        );
    }

    @Test
    void testRegisterNewBorrower_Success() throws Exception {
        when(borrowerService.registerNewBorrower(any(RegisterBorrowerRequest.class))).thenReturn(borrowerResponse);
        mockMvc.perform(post("/api/borrowers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerBorrowerRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(borrowerResponse.id().toString()));
    }

    @Test
    void testRegisterNewBorrower_BorrowerAlreadyExistsException() throws Exception {
        when(borrowerService.registerNewBorrower(any(RegisterBorrowerRequest.class)))
                .thenThrow(new BorrowerAlreadyExistsException("Borrower with email " + registerBorrowerRequest.email() + " already exists."));
        mockMvc.perform(post("/api/borrowers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerBorrowerRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Borrower with email " + registerBorrowerRequest.email() + " already exists."));
    }

    @Test
    void testGetBorrowerById_NotFound() throws Exception {
        UUID nonExistentId = UUID.randomUUID();
        when(borrowerService.getBorrowerById(nonExistentId))
                .thenThrow(new ResourceNotFoundException("Borrower with ID " + nonExistentId + " not found."));
        mockMvc.perform(get("/api/borrowers/{id}", nonExistentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Borrower with ID " + nonExistentId + " not found."));
    }
}