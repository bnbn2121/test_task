package com.example.bankcards.dto;


import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionResponseDto {
    private Integer id;
    private String fromCard;
    private String toCard;
    private BigDecimal amount;
    private Boolean isSuccess;
    private LocalDateTime operationTime;
}
