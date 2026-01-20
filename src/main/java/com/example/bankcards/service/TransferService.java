package com.example.bankcards.service;

import com.example.bankcards.dto.TransactionResponseDto;
import com.example.bankcards.dto.TransferRequestDto;

public interface TransferService {
    TransactionResponseDto transferBetweenCards(TransferRequestDto transferRequestDto);
}
