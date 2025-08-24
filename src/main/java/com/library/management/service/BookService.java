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
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookService {
    private final BookDefinitionRepository bookDefinitionRepository;
    private final BookInstanceRepository bookInstanceRepository;

    private final BookMapper bookMapper;

    @Autowired
    public BookService(BookDefinitionRepository bookDefinitionRepository, BookInstanceRepository bookInstanceRepository, BookMapper bookMapper) {
        this.bookDefinitionRepository = bookDefinitionRepository;
        this.bookInstanceRepository = bookInstanceRepository;
        this.bookMapper = bookMapper;
    }

    @Transactional
    public BookInstanceResponse registerNewBook(RegisterBookRequest registerBookRequest) {
        Optional<BookDefinition> existingBookDefinition = bookDefinitionRepository.findByIsbn(registerBookRequest.isbn());
//      A more functional version can be implemented, however it will cause the repository to be called twice
//      First for validation, second for creating the object or getting it
//      This version is less readable but reduces the number of DB calls
        BookDefinition bookDefinition;
        if (existingBookDefinition.isPresent()) {
            BookDefinition persistedDefinition = existingBookDefinition.get();
            if (!persistedDefinition.getTitle().equals(registerBookRequest.title()) ||
                    !persistedDefinition.getAuthor().equals(registerBookRequest.author())) {

                throw new BookDuplicatedException("A book with this ISBN already exists but has a different title or author.");
            }
            bookDefinition = persistedDefinition;
        } else {
            BookDefinition fromDTOToModel = bookMapper.toModel(registerBookRequest);
            bookDefinition = bookDefinitionRepository.save(fromDTOToModel);
        }
        BookInstance newInstance = new BookInstance();
        newInstance.setBookDefinition(bookDefinition);
        newInstance.setStatus(BookStatus.AVAILABLE);
        BookInstance bookInstance = bookInstanceRepository.save(newInstance);
        return bookMapper.toDto(bookInstance);

    }

    public List<BookInstanceResponse> getAllBooks() {
        return bookMapper.toDtoList(bookInstanceRepository.findAll());
    }

    public Optional<BookInstanceResponse> getBookInstanceById(UUID id) {
        return bookInstanceRepository.findById(id).map(bookMapper::toDto);
    }
}