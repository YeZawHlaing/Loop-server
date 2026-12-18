package com.server.loop.service.serviceImpl;


import java.util.List;

import com.server.loop.common.exception.ResourceNotFoundException;
import com.server.loop.service.R2StorageService;
import org.springframework.stereotype.Service;
import com.server.loop.dto.requestDto.PageRequestDto;
import com.server.loop.dto.responseDto.PageResponseDto;
import com.server.loop.models.Page;
import com.server.loop.models.User;
import com.server.loop.repositories.PageRepository;
import com.server.loop.repositories.UserRepository;
import com.server.loop.service.PageService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;


@Service
@RequiredArgsConstructor
@Transactional
public class PageServiceImpl implements PageService {

    private final PageRepository pageRepository;
    private final UserRepository userRepository;
    private final R2StorageService r2StorageService;

    @Override
    @Transactional
    public PageResponseDto create(Long ownerId, PageRequestDto request) {
        return create(ownerId, request, null);
    }

    @Transactional
    public PageResponseDto create(Long ownerId, PageRequestDto request, MultipartFile pageImageFile) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + ownerId));

        String imageUrl = request.getPageImage();
        if (pageImageFile != null && !pageImageFile.isEmpty()) {
            imageUrl = r2StorageService.uploadImage(pageImageFile, "pages");
        }

        Page page = Page.builder()
                .pageName(request.getPageName())
                .pageImage(imageUrl)
                .viberContact(request.getViberContact())
                .socialUrl(request.getSocialUrl())
                .hotlineNumber(request.getHotlineNumber())
                .email(request.getEmail())
                .address(request.getAddress())
                .owner(owner)
                .build();
        return toDto(pageRepository.save(page));
    }

    @Override
    public PageResponseDto getById(Long id) {
        return toDto(findPage(id));
    }

    @Override
    public List<PageResponseDto> getAll() {
        return pageRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    // Triggered when user clicks the arrow on a post -> find shops matching the post's hashtags
    @Override
    public List<PageResponseDto> getShopsByPostHashtags(Long postId) {
        return pageRepository.findDistinctPagesByPostHashtags(postId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public PageResponseDto update(Long id, PageRequestDto request) {
        Page page = findPage(id);
        page.setPageName(request.getPageName());
        page.setPageImage(request.getPageImage());
        page.setViberContact(request.getViberContact());
        page.setSocialUrl(request.getSocialUrl());
        page.setHotlineNumber(request.getHotlineNumber());
        page.setEmail(request.getEmail());
        page.setAddress(request.getAddress());
        return toDto(pageRepository.save(page));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        pageRepository.delete(findPage(id));
    }

    private Page findPage(Long id) {
        return pageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Page not found: " + id));
    }

    private PageResponseDto toDto(Page p) {
        return PageResponseDto.builder()
                .id(p.getId())
                .pageName(p.getPageName())
                .pageImage(p.getPageImage())
                .viberContact(p.getViberContact())
                .socialUrl(p.getSocialUrl())
                .hotlineNumber(p.getHotlineNumber())
                .email(p.getEmail())
                .address(p.getAddress())
                .ownerId(p.getOwner().getId())
                .ownerUsername(p.getOwner().getUsername())
                .productCount(p.getProducts() != null ? p.getProducts().size() : 0)
                .build();
    }
}