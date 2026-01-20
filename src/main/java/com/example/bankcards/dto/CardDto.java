package com.example.bankcards.dto;

import com.example.bankcards.entity.CardStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class CardDto {
    private Integer id;
    private String secretCardNumber;
    private String ownerFullName;
    private LocalDate expirationDate;
    private BigDecimal balance;
    private CardStatus status;
}
