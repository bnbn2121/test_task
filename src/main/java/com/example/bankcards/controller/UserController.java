package com.example.bankcards.controller;

import com.example.bankcards.dto.RegistrationInfoDto;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/app/users")
@RequiredArgsConstructor
@Tag(name = "User controller", description = "Контроллер для управления юзерами")
public class UserController {
    private final UserService userService;

    @PostMapping("/reg")
    @Operation(summary = "Регистрация нового пользователя")
    @ApiResponse(responseCode = "200", description = "Успешный запрос")
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    public ResponseEntity<UserDto> registerUser(@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Данные для регистрации")
                                          @Valid @RequestBody RegistrationInfoDto registrationInfoDto) {
        UserDto registeredUserDto = userService.registerUser(registrationInfoDto);
        return ResponseEntity.ok(registeredUserDto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    @Operation(summary = "Обновление пользователя")
    @ApiResponse(responseCode = "200", description = "Успешный запрос")
    @ApiResponse(responseCode = "400", description = "Некорректный запрос")
    @ApiResponse(responseCode = "404", description = "Объект не найден")
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    public ResponseEntity<UserDto> updateUser(@Parameter(description = "ID пользователя", required = true, example = "1")
                                                  @PathVariable int id,
                                              @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Данные для обновления")
                                                @Valid @RequestBody UserDto userDto) {
        UserDto updatedUserDto = userService.updateUser(id, userDto);
        return ResponseEntity.ok(updatedUserDto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    @Operation(summary = "Получение пользователя по id")
    @ApiResponse(responseCode = "200", description = "Успешный запрос")
    @ApiResponse(responseCode = "400", description = "Некорректный запрос")
    @ApiResponse(responseCode = "404", description = "Объект не найден")
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    public ResponseEntity<UserDto> getUserById(@Parameter(description = "ID пользователя", required = true, example = "1")
                                                   @PathVariable int id) {
        UserDto user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    @Operation(summary = "Получение всех пользователей")
    @ApiResponse(responseCode = "200", description = "Успешный запрос")
    @ApiResponse(responseCode = "400", description = "Некорректный запрос")
    @ApiResponse(responseCode = "404", description = "Объект не найден")
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<UserDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Удаление пользователя по id")
    @ApiResponse(responseCode = "200", description = "Успешный запрос")
    @ApiResponse(responseCode = "400", description = "Некорректный запрос")
    @ApiResponse(responseCode = "404", description = "Объект не найден")
    @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера")
    public ResponseEntity<String> deleteUserById(@Parameter(description = "ID пользователя", required = true, example = "1")
                                                     @PathVariable int id) {
        userService.deleteUserById(id);
        return ResponseEntity.ok("User deleted");
    }
}
