package com.library.management.mapper;

import com.library.management.dto.response.TransactionResponse;
import com.library.management.model.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import java.util.List;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(source = "bookInstance.id", target = "bookInstanceId")
    @Mapping(source = "borrower.id", target = "borrowerId")
    TransactionResponse toDto(Transaction transaction);

    List<TransactionResponse> toDtoList(List<Transaction> transactions);
}