package com.example.bankcards.service.impl;

import com.example.bankcards.dto.TransactionResponseDto;
import com.example.bankcards.dto.TransferRequestDto;
import com.example.bankcards.util.mapper.TransactionMapper;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransactionRepository;
import com.example.bankcards.service.TransferService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransferServiceImpl implements TransferService {
    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;
    private final TransactionMapper transactionMapper;

    @Override
    @Transactional
    public TransactionResponseDto transferBetweenCards(TransferRequestDto transferRequestDto) {
        Card fromCard = cardRepository.findById(transferRequestDto.getFromCardId()).orElseThrow(() -> new EntityNotFoundException("Card not found"));
        Card toCard = cardRepository.findById(transferRequestDto.getToCardId()).orElseThrow(() -> new EntityNotFoundException("Card not found"));
        BigDecimal amount = transferRequestDto.getAmount();
        validateTransfer(fromCard, toCard, amount);

        Transaction transaction = Transaction.builder()
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(amount)
                .operationTime(LocalDateTime.now())
                .build();

        try {
            withdraw(fromCard, amount);
            deposit(toCard, amount);
            transaction.setIsSuccess(true);
            transactionRepository.save(transaction);
            return transactionMapper.toTransactionResponseDto(transaction);
        } catch (Exception e) {
            saveFailedTransaction(transaction);
            return transactionMapper.toTransactionResponseDto(transaction);
        }
    }

    private void validateTransfer(Card fromCard, Card toCard, BigDecimal amount) {
        if (fromCard.getExpirationDate().isBefore(LocalDate.now())) {
            throw new IllegalStateException("The card is expired");
        }

        if (toCard.getExpirationDate().isBefore(LocalDate.now())) {
            throw new IllegalStateException("The card is expired");
        }

        if (fromCard.getStatus() != CardStatus.ACTIVE || toCard.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalStateException("The cards must be active");
        }
    }

    private void deposit (Card card, BigDecimal amount) {
        card.setBalance(card.getBalance().add(amount));
    }

    private void withdraw (Card card, BigDecimal amount) {
        if (card.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient funds on the card");
        }
        card.setBalance(card.getBalance().subtract(amount));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveFailedTransaction(Transaction transaction) {
        transaction.setIsSuccess(false);
        transactionRepository.save(transaction);
    }
}
