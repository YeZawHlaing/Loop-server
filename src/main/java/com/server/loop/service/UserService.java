package com.server.loop.service;


import com.server.loop.dto.requestDto.UserRequestDto;
import com.server.loop.dto.responseDto.UserResponseDto;

import java.util.List;


public interface UserService {
    UserResponseDto getById(Long id);
    List<UserResponseDto> getAll();
    UserResponseDto update(Long id, UserRequestDto request);
    void delete(Long id);
}