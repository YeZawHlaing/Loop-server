package com.server.loop.service.serviceImpl;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.server.loop.common.constant.Status;
import com.server.loop.dto.requestDto.UserRequestDto;
import com.server.loop.dto.responseDto.UserResponseDto;
import com.server.loop.models.Role;
import com.server.loop.models.User;
import com.server.loop.repositories.RoleRepository;
import com.server.loop.repositories.UserRepository;
import com.server.loop.service.UserService;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

        private final UserRepository userRepository;
        private final RoleRepository roleRepository;
        private final ModelMapper modelMapper;

        @Override
        public UserResponseDto createUser(final UserRequestDto requestDto) {
                if (requestDto.getTelegramUserId() != null
                        && userRepository.existsByTelegramUserId(requestDto.getTelegramUserId())) {
                        throw new EntityExistsException(
                                "Telegram user already exists with ID: " + requestDto.getTelegramUserId());
                }

                if (userRepository.existsByUsername(requestDto.getUsername())) {
                        throw new EntityExistsException(
                                "Username already exists:" + requestDto.getUsername());
                }

                if (requestDto.getEmail() != null && !requestDto.getEmail().isBlank()
                        && userRepository.existsByEmail(requestDto.getEmail())) {
                        throw new EntityExistsException(
                                "Email already exists: " + requestDto.getEmail());
                }

                final Role role = roleRepository.findById(requestDto.getRoleId())
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Role not found with id: " + requestDto.getRoleId()));

                final User user = new User();
                user.setTelegramUserId(requestDto.getTelegramUserId());
                user.setTelegramUsername(requestDto.getTelegramUsername());
                user.setUsername(requestDto.getUsername());
                user.setEmail(requestDto.getEmail() != null && !requestDto.getEmail().isBlank()
                        ? requestDto.getEmail()
                        : null);
                user.setPassword(requestDto.getPassword());
                user.setRole(role);

                final User savedUser = userRepository.save(user);
                return toResponseDto(savedUser, role);
        }

        @Override
        public UserResponseDto getOrCreateTelegramUser(
                final Long telegramUserId, final String telegramUsername, final Long defaultRoleId) {
                return userRepository.findByTelegramUserId(telegramUserId)
                        .map(existing -> toResponseDto(existing, existing.getRole()))
                        .orElseGet(() -> {
                                final Role role = roleRepository.findById(defaultRoleId)
                                        .orElseThrow(() -> new EntityNotFoundException(
                                                "Role not found with id: " + defaultRoleId));

                                String baseUsername = (telegramUsername != null && !telegramUsername.isBlank())
                                        ? telegramUsername.trim()
                                        : "tg_" + telegramUserId;
                                String candidateUsername = baseUsername.length() > 50
                                        ? baseUsername.substring(0, 50)
                                        : baseUsername;

                                if (userRepository.existsByUsername(candidateUsername)) {
                                        String suffix = "_" + telegramUserId;
                                        int maxPrefix = Math.max(1, 50 - suffix.length());
                                        String prefix = candidateUsername.substring(
                                                0, Math.min(candidateUsername.length(), maxPrefix));
                                        candidateUsername = prefix + suffix;
                                }

                                final User user = new User();
                                user.setTelegramUserId(telegramUserId);
                                user.setTelegramUsername(telegramUsername);
                                user.setUsername(candidateUsername);
                                user.setRole(role);

                                final User savedUser = userRepository.save(user);
                                return toResponseDto(savedUser, role);
                        });
        }

        @Override
        @Transactional(readOnly = true)
        public UserResponseDto getUserById(final Long id) {
                final User user = userRepository.findById(id)
                        .orElseThrow(() -> new EntityNotFoundException(
                                "User not found with id:" + id));

                if (user.getStatus() != Status.ACTIVE) {
                        throw new EntityNotFoundException(
                                "User not found with id: " + id);
                }

                return toResponseDto(user, user.getRole());
        }

        @Override
        @Transactional(readOnly = true)
        public List<UserResponseDto> getAllUsers() {
                return userRepository.findAll()
                        .stream()
                        .filter(user -> user.getStatus() == Status.ACTIVE)
                        .map(user -> toResponseDto(user, user.getRole()))
                        .toList();
        }

        // updating password is not included
        @Override
        public UserResponseDto updateUser(final Long id, UserRequestDto requestDto) {
                final User existingUser = userRepository.findById(id)
                        .orElseThrow(() -> new EntityNotFoundException(
                                "User not found with id:" + id));

                // to prohibit updating inactive users
                if (existingUser.getStatus() != Status.ACTIVE) {
                        throw new EntityNotFoundException(
                                "User not found with id: " + id);
                }

                if (userRepository.existsByUsernameAndIdNot(
                        requestDto.getUsername(), id)) {
                        throw new EntityExistsException(
                                "Username already exists:" + requestDto.getUsername());
                }

                if (requestDto.getEmail() != null && !requestDto.getEmail().isBlank()
                        && userRepository.existsByEmailAndIdNot(requestDto.getEmail(), id)) {
                        throw new EntityExistsException(
                                "Email already exists:" + requestDto.getEmail());
                }

                final Role role = roleRepository.findById(requestDto.getRoleId())
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Role not found with id:" + requestDto.getRoleId()));

                if (requestDto.getTelegramUserId() != null) {
                        existingUser.setTelegramUserId(requestDto.getTelegramUserId());
                }
                if (requestDto.getTelegramUsername() != null) {
                        existingUser.setTelegramUsername(requestDto.getTelegramUsername());
                }
                existingUser.setUsername(requestDto.getUsername());
                existingUser.setEmail(requestDto.getEmail() != null && !requestDto.getEmail().isBlank()
                        ? requestDto.getEmail()
                        : null);
                existingUser.setRole(role);

                final User updatedUser = userRepository.save(existingUser);
                return toResponseDto(updatedUser, role);
        }

        @Override
        public void deleteUser(Long id) {
                final User user = userRepository.findById(id)
                        .orElseThrow(() -> new EntityNotFoundException(
                                "User not found with id:" + id));

                if (user.getStatus() != Status.ACTIVE) {
                        throw new EntityNotFoundException(
                                "User not found with id: " + id);
                }

                user.delete();
                userRepository.save(user);
        }

        private UserResponseDto toResponseDto(final User user, final Role role) {
                final UserResponseDto responseDto = modelMapper.map(user, UserResponseDto.class);
                if (role != null) {
                        responseDto.setRoleId(role.getId());
                        responseDto.setRoleName(role.getName());
                }
                return responseDto;
        }
}