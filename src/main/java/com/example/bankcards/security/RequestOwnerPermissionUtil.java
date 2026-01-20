package com.example.bankcards.security;

import com.example.bankcards.dto.TransferRequestDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RequestOwnerPermissionUtil {
    private final UserRepository userRepository;
    private final CardRepository cardRepository;

    public String getCurrentUserEmail() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            throw new IllegalStateException("Authentification data error");
        }
    }

    public boolean isOwner(String targetEmail) {
        String currentUserEmail = getCurrentUserEmail();
        return currentUserEmail.equalsIgnoreCase(targetEmail);
    }

    public boolean isOwner(int targetUserId) {
        String currentUserEmail = getCurrentUserEmail();
        User targetUser = userRepository.findById(targetUserId).orElseThrow(() -> new EntityNotFoundException("User not found"));
        return currentUserEmail.equalsIgnoreCase(targetUser.getEmail());
    }

    public boolean isOwner(User targetUser) {
        String currentUserEmail = getCurrentUserEmail();
        return currentUserEmail.equalsIgnoreCase(targetUser.getEmail());
    }

    public boolean isCardOwner(Card card) {
        String currentUserEmail = getCurrentUserEmail();
        return currentUserEmail.equalsIgnoreCase(card.getOwner().getEmail());
    }

    public boolean isCardOwner(int cardId) {
        String currentUserEmail = getCurrentUserEmail();
        Card card = cardRepository.findById(cardId).orElseThrow(() -> new EntityNotFoundException("Card not found"));
        return currentUserEmail.equalsIgnoreCase(card.getOwner().getEmail());
    }

    public boolean isCardsOwner(TransferRequestDto transferRequestDto) {
        String currentUserEmail = getCurrentUserEmail();

        int fromCardId = transferRequestDto.getFromCardId();
        Card fromCard = cardRepository.findById(fromCardId).orElseThrow(() -> new EntityNotFoundException("Card not found"));
        int toCardId = transferRequestDto.getToCardId();
        Card toCard = cardRepository.findById(toCardId).orElseThrow(() -> new EntityNotFoundException("Card not found"));

        return currentUserEmail.equalsIgnoreCase(fromCard.getOwner().getEmail())
                && currentUserEmail.equalsIgnoreCase(toCard.getOwner().getEmail());
    }
}
