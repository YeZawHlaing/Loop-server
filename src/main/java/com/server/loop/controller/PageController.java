package com.server.loop.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.server.loop.dto.requestDto.PageRequestDto;
import com.server.loop.dto.responseDto.PageResponseDto;
import com.server.loop.service.PageService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/pages")
@RequiredArgsConstructor

public class PageController {

    private final PageService pageService;

    // Create Page
    @PostMapping
    public ResponseEntity<PageResponseDto> createPage(
            @Valid @RequestBody final PageRequestDto requestDto) {
        final PageResponseDto responseDto = pageService.createPage(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    // Get All Pages
    @GetMapping
    public ResponseEntity<List<PageResponseDto>> getPages() {
        final List<PageResponseDto> responseList = pageService.getPages();
        return ResponseEntity.ok(responseList);
    }

    // Get Page by ID
    @GetMapping("/{id}")
    public ResponseEntity<PageResponseDto> getPageById(
            @PathVariable final Long id) {
        final PageResponseDto responseDto = pageService.getPageById(id);
        return ResponseEntity.ok(responseDto);
    }

    // Bulk Get Pages by IDs (/api/v1/pages/bulk?ids=1,2,3)
    @GetMapping("/bulk")
    public ResponseEntity<List<PageResponseDto>> bulkGetPages(
            @RequestParam final List<Long> ids) {
        final List<PageResponseDto> responseList = pageService.bulkGetPages(ids);
        return ResponseEntity.ok(responseList);
    }

    // Get Page by Name (/api/v1/pages/by-name?pageName=...)
    @GetMapping("/by-name")
    public ResponseEntity<PageResponseDto> getPageByName(
            @RequestParam final String pageName) {
        final PageResponseDto responseDto = pageService.getPageByName(pageName);
        return ResponseEntity.ok(responseDto);
    }

    // Patch Update Page
    @PatchMapping("/{id}")
    public ResponseEntity<PageResponseDto> patchUpdatePage(
            @PathVariable final Long id,
            @RequestBody final PageRequestDto requestDto) {
        final PageResponseDto responseDto = pageService.patchUpdatePage(id, requestDto);
        return ResponseEntity.ok(responseDto);
    }

    // Update Page
    @PutMapping("/{id}")
    public ResponseEntity<PageResponseDto> updatePage(
            @PathVariable final Long id,
            @Valid @RequestBody final PageRequestDto requestDto) {
        final PageResponseDto responseDto = pageService.updatePage(id, requestDto);
        return ResponseEntity.ok(responseDto);
    }

    // Delete Page by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePageById(@PathVariable final Long id) {
        pageService.deletePageById(id);
        return ResponseEntity.noContent().build();
    }
}
