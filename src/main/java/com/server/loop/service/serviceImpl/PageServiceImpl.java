package com.server.loop.service.serviceImpl;

import java.time.LocalDateTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.server.loop.common.constant.Status;
import com.server.loop.dto.requestDto.PageRequestDto;
import com.server.loop.dto.responseDto.PageResponseDto;
import com.server.loop.models.Page;
import com.server.loop.models.User;
import com.server.loop.repositories.PageRepository;
import com.server.loop.repositories.UserRepository;
import com.server.loop.service.PageService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional

public class PageServiceImpl implements PageService {
    private final PageRepository pageRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    // Create Page
    @Override
    public PageResponseDto createPage(PageRequestDto requestDto) {

        User owner = findActiveUserOrThrow(requestDto.getOwnerId());

        Page page = new Page();
        page.setPageName(requestDto.getPageName());
        page.setPageImage(requestDto.getPageImage());
        page.setViberContact(requestDto.getViberContact());
        page.setSocialUrl(requestDto.getSocialUrl());
        page.setHotlineNumber(requestDto.getHotlineNumber());
        page.setEmail(requestDto.getEmail());
        page.setAddress(requestDto.getAddress());
        page.setOwner(owner);
        page.setStatus(Status.ACTIVE);
        page.setDeletedAt(null);

        Page savedPage = pageRepository.save(page);
        return mapToResponseDto(savedPage);
    }

    // Get All Active Pages
    @Override
    public List<PageResponseDto> getPages() {
        return pageRepository.findAll()
                .stream()
                .filter(page -> page.getStatus() == Status.ACTIVE)
                .map(this::mapToResponseDto)
                .toList();
    }

    // Get Page by ID
    @Override
    public PageResponseDto getPageById(Long id) {
        Page page = findActivePageOrThrow(id);
        return mapToResponseDto(page);
    }

    // Bulk Get Active Pages by IDs
    @Override
    public List<PageResponseDto> bulkGetPages(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return pageRepository.findAllById(ids)
                .stream()
                .filter(page -> page.getStatus() == Status.ACTIVE)
                .map(this::mapToResponseDto)
                .toList();
    }

    // Soft Delete Page by ID
    @Override
    public void deletePageById(Long id) {
        Page page = findActivePageOrThrow(id);
        page.setStatus(Status.INACTIVE);
        page.setDeletedAt(LocalDateTime.now());
        pageRepository.save(page);
    }

    // Get Page by Name
    @Override
    public PageResponseDto getPageByName(String pageName) {
        Page page = pageRepository.findByPageNameIgnoreCase(pageName)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Page not found with name: " + pageName));

        if (page.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "Page not found with name: " + pageName);
        }

        return mapToResponseDto(page);
    }

    // Patch Update Page (Partial Update)
    @Override
    public PageResponseDto patchUpdatePage(Long id, PageRequestDto requestDto) {
        Page page = findActivePageOrThrow(id);

        if (requestDto.getPageName() != null) {
            page.setPageName(requestDto.getPageName());
        }
        if (requestDto.getPageImage() != null) {
            page.setPageImage(requestDto.getPageImage());
        }
        if (requestDto.getViberContact() != null) {
            page.setViberContact(requestDto.getViberContact());
        }
        if (requestDto.getSocialUrl() != null) {
            page.setSocialUrl(requestDto.getSocialUrl());
        }
        if (requestDto.getHotlineNumber() != null) {
            page.setHotlineNumber(requestDto.getHotlineNumber());
        }
        if (requestDto.getEmail() != null) {
            page.setEmail(requestDto.getEmail());
        }
        if (requestDto.getAddress() != null) {
            page.setAddress(requestDto.getAddress());
        }
        if (requestDto.getOwnerId() != null) {
            User owner = findActiveUserOrThrow(requestDto.getOwnerId());
            page.setOwner(owner);
        }

        // Page updatedPage = pageRepository.save(page);
        // return mapToResponseDto(updatedPage);

        Page updatedPage = pageRepository.saveAndFlush(page);
        return mapToResponseDto(updatedPage);
    }

    // Full Update Page
    @Override
    public PageResponseDto updatePage(Long id, PageRequestDto requestDto) {
        Page page = findActivePageOrThrow(id);
        User owner = findActiveUserOrThrow(requestDto.getOwnerId());

        page.setPageName(requestDto.getPageName());
        page.setPageImage(requestDto.getPageImage());
        page.setViberContact(requestDto.getViberContact());
        page.setSocialUrl(requestDto.getSocialUrl());
        page.setHotlineNumber(requestDto.getHotlineNumber());
        page.setEmail(requestDto.getEmail());
        page.setAddress(requestDto.getAddress());
        page.setOwner(owner);

        Page updatedPage = pageRepository.save(page);
        return mapToResponseDto(updatedPage);
    }

    private Page findActivePageOrThrow(Long id) {
        Page page = pageRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Page not found with ID: " + id));

        if (page.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "Page not found with ID: " + id);
        }

        return page;
    }

    private User findActiveUserOrThrow(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found with ID: " + userId));

        if (user.getStatus() != Status.ACTIVE) {
            throw new EntityNotFoundException(
                    "User not found with ID: " + userId);
        }

        return user;
    }

    private PageResponseDto mapToResponseDto(Page page) {
        PageResponseDto responseDto = modelMapper.map(page, PageResponseDto.class);
        responseDto.setOwnerId(page.getOwner() != null ? page.getOwner().getId() : null);
        return responseDto;
    }
}
