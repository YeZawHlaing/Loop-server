package com.server.loop.service;


import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import com.server.loop.dto.requestDto.ImageServerRequestDto;
import com.server.loop.dto.responseDto.ImageServerResponseDto;

public interface ImageServerService {

    ImageServerResponseDto upload(List<MultipartFile> files, ImageServerRequestDto request);

    ImageServerResponseDto getById(Long id);

    List<ImageServerResponseDto> getAll();

    ImageServerResponseDto appendImages(Long id, List<MultipartFile> files, String folder);

    ImageServerResponseDto deleteImageUrl(Long id, String imageUrl);

    void deleteById(Long id);
}
