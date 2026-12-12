package com.server.loop.service;

import java.util.List;

import com.server.loop.dto.requestDto.PageRequestDto;
import com.server.loop.dto.responseDto.PageResponseDto;

public interface PageService {
    PageResponseDto createPage(PageRequestDto requestDto);

    List<PageResponseDto> getPages();

    PageResponseDto getPageById(Long id);

    List<PageResponseDto> bulkGetPages(List<Long> ids);

    void deletePageById(Long id);

    PageResponseDto getPageByName(String pageName);

    PageResponseDto patchUpdatePage(Long id, PageRequestDto requestDto);

    PageResponseDto updatePage(Long id, PageRequestDto requestDto);

}
