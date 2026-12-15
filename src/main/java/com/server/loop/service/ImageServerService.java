package com.server.loop.service;

import com.server.loop.dto.requestDto.ImageServerRequestDto;
import com.server.loop.dto.responseDto.ImageServerResponseDto;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ImageServerService {

    ImageServerResponseDto createImageServer(
            ImageServerRequestDto dto,
            List<MultipartFile> images
    );

    ImageServerResponseDto getImageServerById(Long imageServerId);

    List<ImageServerResponseDto> getAllImageServers();

    List<ImageServerResponseDto> getImageServersByUserId(Long userId);

    ImageServerResponseDto updateImageServer(
            Long imageServerId,
            ImageServerRequestDto dto,
            List<MultipartFile> images
    );

    void deleteImageServer(Long imageServerId);
}

