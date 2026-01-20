package com.example.bankcards.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferRequestDto {
    private int fromCardId;
    private int toCardId;
    private BigDecimal amount;
}
