package com.library.management.service;

import com.library.management.dto.response.BookInstanceResponse;
import com.library.management.dto.request.RegisterBookRequest;
import com.library.management.exception.BookDuplicatedException;
import com.library.management.mapper.BookMapper;
import com.library.management.model.BookDefinition;
import com.library.management.model.BookInstance;
import com.library.management.model.BookStatus;
import com.library.management.repository.BookDefinitionRepository;
import com.library.management.repository.BookInstanceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookDefinitionRepository bookDefinitionRepository;
    @Mock
    private BookInstanceRepository bookInstanceRepository;
    @Mock
    private BookMapper bookMapper;

    @InjectMocks
    private BookService bookService;

    private RegisterBookRequest registerBookRequest;
    private BookDefinition bookDefinition;
    private BookInstance bookInstance;
    private BookInstanceResponse bookInstanceResponse;

    @BeforeEach
    void setUp() {
        registerBookRequest = new RegisterBookRequest("1234567890123", "Test Title", "Test Author");
        bookDefinition = new BookDefinition();
        bookDefinition.setIsbn("1234567890123");
        bookDefinition.setTitle("Test Title");
        bookDefinition.setAuthor("Test Author");

        bookInstance = new BookInstance();
        bookInstance.setId(UUID.randomUUID());
        bookInstance.setBookDefinition(bookDefinition);
        bookInstance.setStatus(BookStatus.AVAILABLE);

        bookInstanceResponse = new BookInstanceResponse(
                bookInstance.getId(),
                bookDefinition.getIsbn(),
                bookDefinition.getTitle(),
                bookDefinition.getAuthor(),
                bookInstance.getStatus()
        );
    }

    @Test
    void testRegisterNewBook_NewBook() {
        // Given
        when(bookDefinitionRepository.findByIsbn(registerBookRequest.isbn())).thenReturn(Optional.empty());
        when(bookMapper.toModel(registerBookRequest)).thenReturn(bookDefinition);
        when(bookDefinitionRepository.save(bookDefinition)).thenReturn(bookDefinition);
        when(bookInstanceRepository.save(any(BookInstance.class))).thenReturn(bookInstance);
        when(bookMapper.toDto(bookInstance)).thenReturn(bookInstanceResponse);

        // When
        BookInstanceResponse response = bookService.registerNewBook(registerBookRequest);

        // Then
        assertNotNull(response);
        assertEquals(bookInstanceResponse.id(), response.id());
        verify(bookDefinitionRepository, times(1)).findByIsbn(registerBookRequest.isbn());
        verify(bookDefinitionRepository, times(1)).save(any(BookDefinition.class));
        verify(bookInstanceRepository, times(1)).save(any(BookInstance.class));
        verify(bookMapper, times(1)).toModel(registerBookRequest);
        verify(bookMapper, times(1)).toDto(bookInstance);
    }

    @Test
    void testRegisterNewBook_ExistingBookWithSameDetails() {
        // Given
        when(bookDefinitionRepository.findByIsbn(registerBookRequest.isbn())).thenReturn(Optional.of(bookDefinition));
        when(bookInstanceRepository.save(any(BookInstance.class))).thenReturn(bookInstance);
        when(bookMapper.toDto(bookInstance)).thenReturn(bookInstanceResponse);

        // When
        BookInstanceResponse response = bookService.registerNewBook(registerBookRequest);

        // Then
        assertNotNull(response);
        assertEquals(bookInstanceResponse.id(), response.id());
        verify(bookDefinitionRepository, times(1)).findByIsbn(registerBookRequest.isbn());
        verify(bookDefinitionRepository, never()).save(any(BookDefinition.class));
        verify(bookInstanceRepository, times(1)).save(any(BookInstance.class));
        verify(bookMapper, never()).toModel(any());
        verify(bookMapper, times(1)).toDto(bookInstance);
    }

    @Test
    void testRegisterNewBook_ExistingBookWithDifferentDetails_ThrowsException() {
        // Given
        BookDefinition differentBookDefinition = new BookDefinition();
        differentBookDefinition.setIsbn("1234567890123");
        differentBookDefinition.setTitle("Different Title");
        differentBookDefinition.setAuthor("Different Author");
        when(bookDefinitionRepository.findByIsbn(registerBookRequest.isbn())).thenReturn(Optional.of(differentBookDefinition));

        // When & Then
        Exception exception = assertThrows(BookDuplicatedException.class, () -> {
            bookService.registerNewBook(registerBookRequest);
        });

        assertEquals("A book with this ISBN already exists but has a different title or author.", exception.getMessage());
        verify(bookDefinitionRepository, times(1)).findByIsbn(registerBookRequest.isbn());
        verify(bookDefinitionRepository, never()).save(any(BookDefinition.class));
        verify(bookInstanceRepository, never()).save(any(BookInstance.class));
        verify(bookMapper, never()).toModel(any());
        verify(bookMapper, never()).toDto(any());
    }

    @Test
    void testGetAllBooks() {
        // Given
        BookInstance anotherBookInstance = new BookInstance();
        anotherBookInstance.setId(UUID.randomUUID());
        anotherBookInstance.setBookDefinition(new BookDefinition());
        anotherBookInstance.setStatus(BookStatus.AVAILABLE);

        BookInstanceResponse anotherBookInstanceResponse = new BookInstanceResponse(
                anotherBookInstance.getId(),
                "another", "another", "another", BookStatus.AVAILABLE
        );
        List<BookInstance> allInstances = Arrays.asList(bookInstance, anotherBookInstance);
        List<BookInstanceResponse> allResponses = Arrays.asList(bookInstanceResponse, anotherBookInstanceResponse);

        when(bookInstanceRepository.findAll()).thenReturn(allInstances);
        when(bookMapper.toDtoList(allInstances)).thenReturn(allResponses);

        // When
        List<BookInstanceResponse> response = bookService.getAllBooks();

        // Then
        assertNotNull(response);
        assertEquals(2, response.size());
        verify(bookInstanceRepository, times(1)).findAll();
        verify(bookMapper, times(1)).toDtoList(allInstances);
    }

    @Test
    void testGetBookInstanceById_Found() {
        // Given
        UUID instanceId = bookInstance.getId();
        when(bookInstanceRepository.findById(instanceId)).thenReturn(Optional.of(bookInstance));
        when(bookMapper.toDto(bookInstance)).thenReturn(bookInstanceResponse);

        // When
        Optional<BookInstanceResponse> response = bookService.getBookInstanceById(instanceId);

        // Then
        assertTrue(response.isPresent());
        assertEquals(bookInstanceResponse.id(), response.get().id());
        verify(bookInstanceRepository, times(1)).findById(instanceId);
        verify(bookMapper, times(1)).toDto(bookInstance);
    }

    @Test
    void testGetBookInstanceById_NotFound() {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        when(bookInstanceRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        // When
        Optional<BookInstanceResponse> response = bookService.getBookInstanceById(nonExistentId);

        // Then
        assertFalse(response.isPresent());
        verify(bookInstanceRepository, times(1)).findById(nonExistentId);
        verify(bookMapper, never()).toDto(any());
    }
}