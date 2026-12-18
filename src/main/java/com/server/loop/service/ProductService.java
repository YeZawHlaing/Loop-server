package com.server.loop.service;


import com.server.loop.dto.requestDto.ProductRequestDto;
import com.server.loop.dto.responseDto.ProductResponseDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


public interface ProductService {
    ProductResponseDto create(ProductRequestDto request);
    public ProductResponseDto create(ProductRequestDto request, List<MultipartFile> imageFiles);
    ProductResponseDto getById(Long id);
    List<ProductResponseDto> getByPageId(Long pageId);
    ProductResponseDto update(Long id, ProductRequestDto request);
    void delete(Long id);
}