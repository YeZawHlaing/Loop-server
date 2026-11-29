package com.server.loop.service.serviceImpl;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.server.loop.common.constant.Status;
import com.server.loop.dto.requestDto.UserRequestDto;
import com.server.loop.dto.responseDto.UserResponseDto;
import com.server.loop.models.Role;
import com.server.loop.models.User;
import com.server.loop.repositories.RoleRepository;
import com.server.loop.repositories.UserRepository;
import com.server.loop.service.UserService;

import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

        private final UserRepository userRepository;
        private final RoleRepository roleRepository;
        private final ModelMapper modelMapper;

        @Override
        public UserResponseDto createUser(final UserRequestDto requestDto) {
                if (userRepository.existsByUsername(requestDto.getUsername())) {
                        throw new EntityExistsException(
                                        "Username already exists:" + requestDto.getUsername());
                }

                if (userRepository.existsByEmail(requestDto.getEmail())) {
                        throw new EntityExistsException(
                                        "Email already exists: " + requestDto.getEmail());
                }

                final Role role = roleRepository.findById(requestDto.getRoleId())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Role not found with id: " + requestDto.getRoleId()));

                final User user = new User();

                user.setUsername(requestDto.getUsername());
                user.setEmail(requestDto.getEmail());
                user.setPassword(requestDto.getPassword());
                user.setRole(role);

                final User savedUser = userRepository.save(user);

                final UserResponseDto responseDto = modelMapper.map(
                                savedUser, UserResponseDto.class);

                responseDto.setRoleId(role.getId());
                responseDto.setRoleName(role.getName());

                return responseDto;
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

                final UserResponseDto responseDto = modelMapper.map(user, UserResponseDto.class);

                responseDto.setRoleId(user.getRole().getId());
                responseDto.setRoleName(user.getRole().getName());

                return responseDto;

        }

        @Override
        @Transactional(readOnly = true)
        public List<UserResponseDto> getAllUsers() {
                return userRepository.findAll()
                                .stream()
                                .filter(user -> user.getStatus() == Status.ACTIVE)
                                .map(user -> {
                                        UserResponseDto responseDto = modelMapper.map(
                                                        user, UserResponseDto.class);

                                        responseDto.setRoleId(user.getRole().getId());
                                        responseDto.setRoleName(user.getRole().getName());

                                        return responseDto;

                                })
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

                if (userRepository.existsByEmailAndIdNot(
                                requestDto.getEmail(), id)) {
                        throw new EntityExistsException(
                                        "Email already exists:" + requestDto.getEmail());

                }

                final Role role = roleRepository.findById(requestDto.getRoleId())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Role not found with id:" + requestDto.getRoleId()));

                existingUser.setUsername(requestDto.getUsername());
                existingUser.setEmail(requestDto.getEmail());

                existingUser.setRole(role);

                final User updatedUser = userRepository.save(existingUser);

                final UserResponseDto responseDto = modelMapper.map(
                                updatedUser, UserResponseDto.class);

                responseDto.setRoleId(role.getId());
                responseDto.setRoleName(role.getName());

                return responseDto;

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
}
