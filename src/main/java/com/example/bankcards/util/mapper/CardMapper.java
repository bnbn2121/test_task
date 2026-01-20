package com.example.bankcards.util.mapper;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.entity.Card;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CardMapper {

    @Mapping(target = "secretCardNumber", expression = "java(maskCardNumber(card.getCardNumber()))")
    @Mapping(target = "ownerFullName", expression = "java(getOwnerFullName(card))")
    CardDto toCardDto(Card card);

    default String maskCardNumber(String cardNumber) {
        if (cardNumber != null) {
            return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
        }
        return "**** **** **** ****";
    }

    default String getOwnerFullName(Card card) {
        if (card.getOwner() == null) {
            return "Неизвестный владелец";
        }
        return "%s %s".formatted(card.getOwner().getFirstName(), card.getOwner().getLastName());
    }
}
