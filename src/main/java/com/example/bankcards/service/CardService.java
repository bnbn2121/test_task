package com.example.bankcards.service;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.entity.CardStatus;

import java.util.List;

public interface CardService {
    List<CardDto> getListCardsByUserId(int userId, int pageNumber, int pageSize);
    CardDto getCardById(int id);
    CardDto addNewCardByUserId(int userId);
    void deleteCardById(int id);
    CardDto changeCardStatusById(int id, CardStatus newCardStatus);
}
