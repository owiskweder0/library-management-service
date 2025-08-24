package com.library.management.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.management.dto.response.BookInstanceResponse;
import com.library.management.dto.request.RegisterBookRequest;
import com.library.management.exception.BookDuplicatedException;
import com.library.management.model.BookStatus;
import com.library.management.service.BookService;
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

import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@ExtendWith(SpringExtension.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookService bookService;

    private ObjectMapper objectMapper;
    private RegisterBookRequest registerBookRequest;
    private BookInstanceResponse bookInstanceResponse;

    @TestConfiguration
    static class TestConfig {
        @Bean
        public BookService bookService() {
            return Mockito.mock(BookService.class);
        }
    }

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        registerBookRequest = new RegisterBookRequest("9780321765723", "Test Title", "Test Author");
        bookInstanceResponse = new BookInstanceResponse(
                UUID.randomUUID(), "9780321765723", "Test Title", "Test Author", BookStatus.AVAILABLE
        );
    }

    @Test
    void testRegisterNewBook_Success() throws Exception {
        when(bookService.registerNewBook(any(RegisterBookRequest.class))).thenReturn(bookInstanceResponse);
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerBookRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(bookInstanceResponse.id().toString()));
    }

    @Test
    void testRegisterNewBook_BookDuplicatedException() throws Exception {
        when(bookService.registerNewBook(any(RegisterBookRequest.class)))
                .thenThrow(new BookDuplicatedException("A book with this ISBN already exists but has a different title or author."));
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerBookRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("A book with this ISBN already exists but has a different title or author."));
    }

    @Test
    void testGetBookInstanceById_NotFound() throws Exception {
        UUID nonExistentId = UUID.randomUUID();
        when(bookService.getBookInstanceById(nonExistentId)).thenReturn(Optional.empty());
        mockMvc.perform(get("/api/books/{id}", nonExistentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Book instance with ID " + nonExistentId + " not found."));
    }

    @Test
    void testGetBookInstanceById_Found() throws Exception {
        when(bookService.getBookInstanceById(bookInstanceResponse.id())).thenReturn(Optional.of(bookInstanceResponse));
        mockMvc.perform(get("/api/books/{id}", bookInstanceResponse.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bookInstanceResponse.id().toString()));
    }
}