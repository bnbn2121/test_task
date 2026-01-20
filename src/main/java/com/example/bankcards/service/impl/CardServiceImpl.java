package com.example.bankcards.service.impl;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.util.mapper.CardMapper;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.CardService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {
    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardMapper cardMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CardDto> getListCardsByUserId(int userId, int pageNumber, int pageSize) {
        User user = userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (pageNumber < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }

        if (pageSize <= 0) {
            throw new IllegalArgumentException("Page size must be positive");
        }

        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("id").ascending());
        Page<Card> pageCards = cardRepository.findByOwnerId(userId, pageable);

        if (pageCards.getTotalPages() > 0 && pageNumber >= pageCards.getTotalPages()) {
            throw new IllegalArgumentException("Page number must be <= " + (pageCards.getTotalPages() - 1));
        }

        List<CardDto> cardDtos = pageCards.getContent().stream()
                .map(card -> cardMapper.toCardDto(card))
                .toList();
        return cardDtos;
    }

    @Override
    @Transactional(readOnly = true)
    public CardDto getCardById(int id) {
        Card card = cardRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Card not found"));
        return cardMapper.toCardDto(card);
    }

    @Override
    @Transactional
    public CardDto addNewCardByUserId(int userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        String cardNumber = generateCardNumber();
        while (cardRepository.existsByCardNumber(cardNumber)) {
            cardNumber = generateCardNumber();
        }

        Card card = Card.builder()
                .cardNumber(cardNumber)
                .owner(user)
                .expirationDate(LocalDate.now().plusYears(3))
                .balance(BigDecimal.ZERO)
                .status(CardStatus.BLOCKED)
                .build();

        Card savedCard = cardRepository.save(card);
        return cardMapper.toCardDto(savedCard);
    }

    private String generateCardNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < 16; i++) {
            sb.append(random.nextInt(10));
        }

        return sb.toString();
    }

    @Override
    @Transactional
    public void deleteCardById(int id) {
        Card card = cardRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Card not found"));
        if (card.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalStateException("Cannot delete card with positive balance");
        }

        cardRepository.deleteById(id);
    }

    @Override
    @Transactional
    public CardDto changeCardStatusById(int id, CardStatus newCardStatus) {
        Card card = cardRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Card not found"));
        card.setStatus(newCardStatus);
        cardRepository.save(card);
        return cardMapper.toCardDto(card);
    }
}
