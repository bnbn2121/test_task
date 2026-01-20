package com.example.bankcards.service.impl;

import com.example.bankcards.dto.RegistrationInfoDto;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.util.mapper.UserMapper;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public UserDto registerUser(RegistrationInfoDto registrationInfoDto) {
        validateRegInfo(registrationInfoDto);
        User userByRegInfo = createUserByRegInfo(registrationInfoDto);
        User savedUser = userRepository.save(userByRegInfo);
        return userMapper.toUserDto(savedUser);
    }

    @Override
    @Transactional
    public UserDto updateUser(int id, UserDto userDto) {
        validateUserDto(userDto);
        User user = userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (!user.getEmail().equalsIgnoreCase(userDto.getEmail())) {
            if (userRepository.existsByEmail(userDto.getEmail())) {
                throw new IllegalArgumentException("User with such email already exists");
            }
            user.setEmail(userDto.getEmail());
        }

        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setRole(userDto.getRole());

        User updatedUser = userRepository.save(user);
        return userMapper.toUserDto(updatedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getUserById(int id) {
        User user = userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found"));
        return userMapper.toUserDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        List<User> users = userRepository.findAll();
        return userMapper.toUserDtoList(users);
    }

    @Override
    @Transactional
    public void deleteUserById(int id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    private User createUserByRegInfo(RegistrationInfoDto registrationInfoDto) {
        User user = User.builder()
                .email(registrationInfoDto.getEmail())
                .password(passwordEncoder.encode(registrationInfoDto.getPassword()))
                .cards(new ArrayList<>())
                .role(Role.ROLE_USER)
                .firstName(registrationInfoDto.getFirstName())
                .lastName(registrationInfoDto.getLastName())
                .build();
        return user;
    }

    private void validateRegInfo(RegistrationInfoDto registrationInfoDto) {
        if (registrationInfoDto == null) {
            throw new IllegalArgumentException("Registration info cannot be null");
        }

        if (registrationInfoDto.getEmail() == null) {
            throw new IllegalArgumentException("Email cannot be null");
        }

        if (userRepository.existsByEmail(registrationInfoDto.getEmail())) {
            throw new IllegalArgumentException("User with such email already exists");
        }

        if (registrationInfoDto.getFirstName() == null) {
            throw new IllegalArgumentException("First name cannot be null");
        }

        if (registrationInfoDto.getLastName() == null) {
            throw new IllegalArgumentException("Last name cannot be null");
        }

        if (registrationInfoDto.getPassword() == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
    }

    private void validateUserDto(UserDto userDto) {
        if (userDto == null) {
            throw new IllegalArgumentException("User DTO cannot be null");
        }

        if (userDto.getEmail() == null) {
            throw new IllegalArgumentException("Email cannot be null");
        }

        if (userDto.getFirstName() == null) {
            throw new IllegalArgumentException("First name cannot be null");
        }

        if (userDto.getLastName() == null) {
            throw new IllegalArgumentException("Last name cannot be null");
        }

        if (userDto.getRole() == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }
    }
}
