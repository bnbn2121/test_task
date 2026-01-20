package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDto;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/app/cards")
@RequiredArgsConstructor
@Tag(name = "Card controller", description = "Контроллер для управления картами")
public class CardController {
    private final CardService cardService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/users/{userId}")
    @Operation(summary = "Добавить новую карту для пользователя")
    @ApiResponse(responseCode = "200", description = "Успешный запрос")
    @ApiResponse(responseCode = "400", description = "Некорректный запрос")
    @ApiResponse(responseCode = "404", description = "Объект не найден")
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    public ResponseEntity<CardDto> addCardForUser(@Parameter(description = "ID пользователя", required = true, example = "1")
                                                      @PathVariable int userId) {
        CardDto cardDto = cardService.addNewCardByUserId(userId);
        return ResponseEntity.ok(cardDto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/activate")
    @Operation(summary = "Активировать карту пользователя")
    @ApiResponse(responseCode = "200", description = "Успешный запрос")
    @ApiResponse(responseCode = "400", description = "Некорректный запрос")
    @ApiResponse(responseCode = "404", description = "Объект не найден")
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    public ResponseEntity<CardDto> activateCardById(@Parameter(description = "ID карты", required = true, example = "1")
                                                        @PathVariable int id) {
        CardDto cardDto = cardService.changeCardStatusById(id, CardStatus.ACTIVE);
        return ResponseEntity.ok(cardDto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/block")
    @Operation(summary = "Заблокировать карту пользователя")
    @ApiResponse(responseCode = "200", description = "Успешный запрос")
    @ApiResponse(responseCode = "400", description = "Некорректный запрос")
    @ApiResponse(responseCode = "404", description = "Объект не найден")
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    public ResponseEntity<CardDto> blockCardById(@Parameter(description = "ID карты", required = true, example = "1")
                                                     @PathVariable int id) {
        CardDto cardDto = cardService.changeCardStatusById(id, CardStatus.BLOCKED);
        return ResponseEntity.ok(cardDto);
    }

    @PreAuthorize("hasRole('ADMIN') or (hasRole('USER') and @requestOwnerPermissionUtil.isCardOwner(#id))")
    @GetMapping("/{id}")
    @Operation(summary = "Просмотреть карту пользователя")
    @ApiResponse(responseCode = "200", description = "Успешный запрос")
    @ApiResponse(responseCode = "400", description = "Некорректный запрос")
    @ApiResponse(responseCode = "404", description = "Объект не найден")
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    public ResponseEntity<CardDto> getCardById(@Parameter(description = "ID карты", required = true, example = "1")
                                                   @PathVariable int id) {
        CardDto cardDto = cardService.getCardById(id);
        return ResponseEntity.ok(cardDto);
    }

    @PreAuthorize("hasRole('ADMIN') or (hasRole('USER') and @requestOwnerPermissionUtil.isOwner(#userId))")
    @GetMapping("/users/{userId}")
    @Operation(summary = "Просмотреть список карт пользователя")
    @ApiResponse(responseCode = "200", description = "Успешный запрос")
    @ApiResponse(responseCode = "400", description = "Некорректный запрос")
    @ApiResponse(responseCode = "404", description = "Объект не найден")
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    public ResponseEntity<List<CardDto>> getListUserCards(@Parameter(description = "ID пользователя", required = true, example = "1")
                                                              @PathVariable int userId,
                                                          @Parameter(description = "Номер страницы для отображения", required = true, example = "1")
                                                          @RequestParam int page) {
        List<CardDto> cards = cardService.getListCardsByUserId(userId, page, 3);
        return ResponseEntity.ok(cards);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить карту пользователя")
    @ApiResponse(responseCode = "200", description = "Успешный запрос")
    @ApiResponse(responseCode = "400", description = "Некорректный запрос")
    @ApiResponse(responseCode = "404", description = "Объект не найден")
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    public ResponseEntity<String> deleteCardById(@Parameter(description = "Id карты", required = true, example = "1")
                                                     @PathVariable int id) {
        cardService.deleteCardById(id);
        return ResponseEntity.ok("Card was deleted");
    }
}
