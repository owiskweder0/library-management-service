package com.library.management.mapper;

import com.library.management.dto.response.BookInstanceResponse;
import com.library.management.dto.request.RegisterBookRequest;
import com.library.management.model.BookDefinition;
import com.library.management.model.BookInstance;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface BookMapper {
    @Mapping(source = "bookDefinition.isbn", target = "isbn")
    @Mapping(source = "bookDefinition.title", target = "title")
    @Mapping(source = "bookDefinition.author", target = "author")
    BookInstanceResponse toDto(BookInstance bookInstance);

    BookDefinition toModel(RegisterBookRequest registerBookRequest);

    List<BookInstanceResponse> toDtoList(List<BookInstance> bookInstances);
}