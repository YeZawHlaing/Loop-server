package com.server.loop.service.serviceImpl;


import java.util.List;
import com.server.loop.dto.requestDto.UserRequestDto;
import com.server.loop.dto.responseDto.UserResponseDto;
import com.server.loop.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.server.loop.models.User;
import com.server.loop.repositories.RoleRepository;
import com.server.loop.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import com.server.loop.common.exception.ResourceNotFoundException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

        private final UserRepository userRepository;
        private final RoleRepository roleRepository;

        @Override
        public UserResponseDto getById(Long id) {
                return toDto(findUser(id));
        }

        @Override
        public List<UserResponseDto> getAll() {
                return userRepository.findAll().stream()
                        .map(this::toDto)
                        .toList();
        }

        @Override
        @Transactional
        public UserResponseDto update(Long id, UserRequestDto request) {
                User user = findUser(id);

                if (request.getUsername() != null
                        && userRepository.existsByUsernameIgnoreCaseAndIdNot(request.getUsername(), id)) {
                        throw new IllegalArgumentException("Username already in use: " + request.getUsername());
                }
                if (request.getEmail() != null
                        && userRepository.existsByEmailIgnoreCaseAndIdNot(request.getEmail(), id)) {
                        throw new IllegalArgumentException("Email already in use: " + request.getEmail());
                }

                user.setUsername(request.getUsername());
                user.setEmail(request.getEmail());
                user.setTelegramUserId(request.getTelegramUserId());
                user.setTelegramUsername(request.getTelegramUsername());

                if (request.getRoleId() != null) {
                        user.setRole(roleRepository.findById(request.getRoleId())
                                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + request.getRoleId())));
                }
                return toDto(userRepository.save(user));
        }

        @Override
        @Transactional
        public void delete(Long id) {
                userRepository.delete(findUser(id));
        }

        private User findUser(Long id) {
                return userRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        }

        private UserResponseDto toDto(User u) {
                return UserResponseDto.builder()
                        .id(u.getId())
                        .username(u.getUsername())
                        .email(u.getEmail())
                        .emailVerified(u.isEmailVerified())
                        .telegramUserId(u.getTelegramUserId())
                        .telegramUsername(u.getTelegramUsername())
                        .roleId(u.getRole() != null ? u.getRole().getId() : null)
                        .roleName(u.getRole() != null ? u.getRole().getName() : null)
                        .build();
        }
}