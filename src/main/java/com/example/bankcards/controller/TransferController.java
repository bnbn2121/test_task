package com.example.bankcards.controller;

import com.example.bankcards.dto.TransactionResponseDto;
import com.example.bankcards.dto.TransferRequestDto;
import com.example.bankcards.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/app/transfer")
@RequiredArgsConstructor
@Tag(name = "Transfer controller", description = "Контроллер для управления переводами")
public class TransferController {
    private final TransferService transferService;

    @PreAuthorize("hasRole('USER') and @requestOwnerPermissionUtil.isCardsOwner(#transferRequestDto)")
    @PostMapping
    @Operation(summary = "Перевод между картами")
    @ApiResponse(responseCode = "200", description = "Успешный запрос")
    @ApiResponse(responseCode = "400", description = "Некорректный запрос")
    @ApiResponse(responseCode = "404", description = "Объект не найден")
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    public ResponseEntity<TransactionResponseDto> transferBetweenCards(@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Данные для перевода")
                                                                           @RequestBody TransferRequestDto transferRequestDto) {
        TransactionResponseDto transactionResponseDto = transferService.transferBetweenCards(transferRequestDto);
        return ResponseEntity.ok(transactionResponseDto);
    }
}
