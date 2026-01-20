package com.example.bankcards.service;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.impl.CardServiceImpl;
import com.example.bankcards.util.mapper.CardMapper;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CardMapper cardMapper;

    @InjectMocks
    private CardServiceImpl cardService;

    private User testUser;
    private Card testCard;
    private CardDto testCardDto;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1)
                .email("test@test.com")
                .firstName("TestName")
                .lastName("TestSurname")
                .role(Role.ROLE_USER)
                .build();

        testCard = Card.builder()
                .id(1)
                .cardNumber("1234567812345678")
                .owner(testUser)
                .expirationDate(LocalDate.now().plusYears(3))
                .balance(BigDecimal.valueOf(1000.00))
                .status(CardStatus.ACTIVE)
                .build();

        testCardDto = CardDto.builder()
                .id(1)
                .secretCardNumber("1234567812345678")
                .balance(BigDecimal.valueOf(1000.00))
                .status(CardStatus.ACTIVE)
                .expirationDate(LocalDate.now().plusYears(3))
                .ownerFullName("testName testSurname")
                .build();
    }

    @Test
    void testGetListCardsByUserId_Success() {
        // Arrange
        int userId = 1;
        int pageNumber = 0;
        int pageSize = 3;

        Page<Card> cardPage = new PageImpl<>(List.of(testCard));

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(cardRepository.findByOwnerId(eq(userId), any(Pageable.class))).thenReturn(cardPage);
        when(cardMapper.toCardDto(testCard)).thenReturn(testCardDto);

        // Act
        List<CardDto> result = cardService.getListCardsByUserId(userId, pageNumber, pageSize);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testCardDto, result.get(0));

        verify(userRepository).findById(userId);
        verify(cardRepository).findByOwnerId(anyInt(), any(Pageable.class));
        verify(cardMapper).toCardDto(testCard);
    }

    @Test
    void testGetListCardsByUserId_UserNotFound() {
        // Arrange
        int userId = 999;
        int pageNumber = 0;
        int pageSize = 3;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> cardService.getListCardsByUserId(userId, pageNumber, pageSize)
        );

        assertEquals("User not found", exception.getMessage());
        verifyNoInteractions(cardRepository, cardMapper);
    }

    @Test
    void testGetListCardsByUserId_NegativePageNumber() {
        // Arrange
        int userId = 1;
        int pageNumber = -1;
        int pageSize = 3;
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> cardService.getListCardsByUserId(userId, pageNumber, pageSize)
        );

        assertEquals("Page number cannot be negative", exception.getMessage());
        verify(userRepository).findById(userId);
        verifyNoInteractions(cardRepository, cardMapper);
    }

    @Test
    void testGetListCardsByUserId_InvalidPageSize() {
        // Arrange
        int userId = 1;
        int pageNumber = 1;
        int pageSize = -3;
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> cardService.getListCardsByUserId(userId, pageNumber, pageSize)
        );

        assertEquals("Page size must be positive", exception.getMessage());
        verify(userRepository).findById(userId);
        verifyNoInteractions(cardRepository, cardMapper);
    }

    @Test
    void testGetCardById_Success() {
        // Arrange
        int cardId = 1;
        when(cardRepository.findById(cardId)).thenReturn(Optional.of(testCard));
        when(cardMapper.toCardDto(testCard)).thenReturn(testCardDto);

        // Act
        CardDto result = cardService.getCardById(cardId);

        // Assert
        assertNotNull(result);
        assertEquals(testCardDto, result);

        verify(cardRepository).findById(cardId);
        verify(cardMapper).toCardDto(testCard);
    }

    @Test
    void testGetCardById_CardNotFound() {
        // Arrange
        int cardId = 999;
        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> cardService.getCardById(cardId)
        );

        assertEquals("Card not found", exception.getMessage());
        verify(cardRepository).findById(cardId);
        verifyNoInteractions(cardMapper);
    }

    @Test
    void testAddNewCardByUserId_Success() {
        // Arrange
        int userId = 1;
        String generatedCardNumber = "1111222233334444";
        testCard.setStatus(CardStatus.BLOCKED);
        testCardDto.setStatus(CardStatus.BLOCKED);


        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(cardRepository.existsByCardNumber(anyString()))
                .thenReturn(false);
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);
        when(cardMapper.toCardDto(testCard)).thenReturn(testCardDto);

        // Act
        CardDto result = cardService.addNewCardByUserId(userId);

        // Assert
        assertNotNull(result);
        assertEquals(testCardDto, result);
        assertEquals(CardStatus.BLOCKED, result.getStatus());
        assertEquals(BigDecimal.valueOf(1000.00), result.getBalance());

        verify(userRepository).findById(userId);
        verify(cardRepository, atLeastOnce()).existsByCardNumber(anyString());
        verify(cardRepository).save(any(Card.class));
        verify(cardMapper).toCardDto(testCard);
    }

    @Test
    void testAddNewCardByUserId_UserNotFound() {
        // Arrange
        int userId = 999;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> cardService.addNewCardByUserId(userId)
        );

        assertEquals("User not found", exception.getMessage());
        verify(userRepository).findById(userId);
        verifyNoInteractions(cardRepository, cardMapper);
    }

    @Test
    void testDeleteCardById_Success() {
        // Arrange
        int cardId = 1;
        testCard.setBalance(BigDecimal.ZERO);

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(testCard));
        doNothing().when(cardRepository).deleteById(cardId);

        // Act
        cardService.deleteCardById(cardId);

        // Assert
        verify(cardRepository).findById(cardId);
        verify(cardRepository).deleteById(cardId);
    }

    @Test
    void testDeleteCardById_CardNotFound() {
        // Arrange
        int cardId = 999;
        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> cardService.deleteCardById(cardId)
        );

        assertEquals("Card not found", exception.getMessage());
        verify(cardRepository).findById(cardId);
        verify(cardRepository, never()).deleteById(anyInt());
    }

    @Test
    void testDeleteCardById_PositiveBalance() {
        // Arrange
        int cardId = 1;

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(testCard));

        // Act & Assert
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> cardService.deleteCardById(cardId)
        );

        assertEquals("Cannot delete card with positive balance", exception.getMessage());
        verify(cardRepository).findById(cardId);
        verify(cardRepository, never()).deleteById(anyInt());
    }

    @Test
    void testChangeCardStatusById_Success() {
        // Arrange
        int cardId = 1;
        CardStatus newStatus = CardStatus.EXPIRED;

        when(cardRepository.findById(cardId)).thenReturn(Optional.of(testCard));
        when(cardRepository.save(testCard)).thenReturn(testCard);
        when(cardMapper.toCardDto(testCard)).thenReturn(testCardDto);

        // Act
        CardDto result = cardService.changeCardStatusById(cardId, newStatus);

        // Assert
        assertNotNull(result);
        assertEquals(CardStatus.EXPIRED, testCard.getStatus());

        verify(cardRepository).findById(cardId);
        verify(cardRepository).save(testCard);
        verify(cardMapper).toCardDto(testCard);
    }

    @Test
    void testChangeCardStatusById_CardNotFound() {
        // Arrange
        int cardId = 999;
        when(cardRepository.findById(cardId)).thenReturn(Optional.empty());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> cardService.changeCardStatusById(cardId, CardStatus.ACTIVE)
        );

        assertEquals("Card not found", exception.getMessage());
        verify(cardRepository).findById(cardId);
        verify(cardRepository, never()).save(any());
        verifyNoInteractions(cardMapper);
    }
}