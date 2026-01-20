package com.example.bankcards.service;

import com.example.bankcards.dto.RegistrationInfoDto;
import com.example.bankcards.dto.UserDto;
import jakarta.validation.Valid;

import java.util.List;

public interface UserService {
    UserDto registerUser(@Valid RegistrationInfoDto registrationInfoDto);
    UserDto updateUser(int id, @Valid UserDto userDto);
    UserDto getUserById(int id);
    void deleteUserById(int id);
    List<UserDto> getAllUsers();
}

