package com.example.bankcards.util.mapper;

import com.example.bankcards.dto.TransactionResponseDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TransactionMapper {

    @Mapping(target = "fromCard", expression = "java(maskCardNumber(transaction.getFromCard().getCardNumber()))")
    @Mapping(target = "toCard", expression = "java(maskCardNumber(transaction.getToCard().getCardNumber()))")
    TransactionResponseDto toTransactionResponseDto(Transaction transaction);

    default String maskCardNumber(String cardNumber) {
        if (cardNumber != null) {
            return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
        }
        return "**** **** **** ****";
    }
}
