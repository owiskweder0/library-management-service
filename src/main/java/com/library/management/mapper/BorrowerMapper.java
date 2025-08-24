package com.library.management.mapper;

import com.library.management.dto.response.BorrowerResponse;
import com.library.management.dto.request.RegisterBorrowerRequest;
import com.library.management.model.Borrower;
import org.mapstruct.Mapper;
import java.util.List;

@Mapper(componentModel = "spring")
public interface BorrowerMapper {

    BorrowerResponse toDto(Borrower borrower);

    List<BorrowerResponse> toDtoList(List<Borrower> borrowers);

    Borrower toEntity(RegisterBorrowerRequest dto);
}