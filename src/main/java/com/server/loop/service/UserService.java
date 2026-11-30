package com.server.loop.service;

import java.util.List;

import com.server.loop.dto.requestDto.UserRequestDto;
import com.server.loop.dto.responseDto.UserResponseDto;

public interface UserService {

    UserResponseDto createUser(UserRequestDto requestDto);

    UserResponseDto getUserById(Long id);

    List<UserResponseDto> getAllUsers();

    UserResponseDto updateUser(Long id, UserRequestDto requestDto);

    void deleteUser(Long id);

}
