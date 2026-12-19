package com.server.loop.service.serviceImpl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.server.loop.common.exception.ResourceNotFoundException;
import com.server.loop.dto.requestDto.ProductRequestDto;
import com.server.loop.dto.responseDto.ProductResponseDto;
import com.server.loop.models.*;
import com.server.loop.service.ProductService;
import com.server.loop.service.R2StorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.server.loop.repositories.HashtagRepository;
import com.server.loop.repositories.ImageServerRepository;
import com.server.loop.repositories.PageRepository;
import com.server.loop.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final PageRepository pageRepository;
    private final HashtagRepository hashtagRepository;
    private final ImageServerRepository imageServerRepository;
    private final R2StorageService r2StorageService;


    @Override
    @Transactional
    public ProductResponseDto create(ProductRequestDto request) {
        return create(request, List.of());
    }

    @Transactional
    public ProductResponseDto create(ProductRequestDto request, List<MultipartFile> imageFiles) {
        Page page = pageRepository.findById(request.getPageId())
                .orElseThrow(() -> new ResourceNotFoundException("Page not found: " + request.getPageId()));

        ImageServer imageServer = resolveImageServer(request.getImageServerId());
        if (imageFiles != null && !imageFiles.isEmpty()) {
            imageServer = saveUploadedImageServer(imageFiles, "products", page.getOwner());
        }

        Set<Hashtag> hashtags = resolveHashtags(request.getHashtagIds());

        Product product = Product.builder()
                .productName(request.getProductName())
                .description(request.getDescription())
                .quantity(request.getQuantity())
                .price(request.getPrice())
                .minHeight(request.getMinHeight())
                .maxHeight(request.getMaxHeight())
                .minWeight(request.getMinWeight())
                .maxWeight(request.getMaxWeight())
                .page(page)
                .imageServer(imageServer)
                .hashtags(hashtags)
                .build();
        return toDto(productRepository.save(product));
    }

    private ImageServer saveUploadedImageServer(List<MultipartFile> files, String folder, User uploader) {
        List<String> urls = files.stream()
                .filter(f -> f != null && !f.isEmpty())
                .map(f -> r2StorageService.uploadImage(f, folder))
                .toList();
        ImageServer server = ImageServer.builder()
                .imageUrls(new ArrayList<>(urls))
                .uploadedBy(uploader)
                .build();
        server.syncSlotColumns();
        return imageServerRepository.save(server);
    }


    @Override
    public ProductResponseDto getById(Long id) {
        return toDto(findProduct(id));
    }

    @Override
    public List<ProductResponseDto> getByPageId(Long pageId) {
        return productRepository.findByPageId(pageId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public ProductResponseDto update(Long id, ProductRequestDto request) {
        Product product = findProduct(id);
        product.setProductName(request.getProductName());
        product.setDescription(request.getDescription());
        product.setQuantity(request.getQuantity());
        product.setPrice(request.getPrice());
        product.setMinHeight(request.getMinHeight());
        product.setMaxHeight(request.getMaxHeight());
        product.setMinWeight(request.getMinWeight());
        product.setMaxWeight(request.getMaxWeight());
        product.setImageServer(resolveImageServer(request.getImageServerId()));
        product.setHashtags(resolveHashtags(request.getHashtagIds()));
        return toDto(productRepository.save(product));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        productRepository.delete(findProduct(id));
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    private ImageServer resolveImageServer(Long id) {
        if (id == null) return null;
        return imageServerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ImageServer not found: " + id));
    }

    private Set<Hashtag> resolveHashtags(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) return new HashSet<>();
        return new HashSet<>(hashtagRepository.findAllById(ids));
    }

    private ProductResponseDto toDto(Product p) {
        return ProductResponseDto.builder()
                .id(p.getId())
                .productName(p.getProductName())
                .description(p.getDescription())
                .quantity(p.getQuantity())
                .price(p.getPrice())
                .minHeight(p.getMinHeight())
                .maxHeight(p.getMaxHeight())
                .minWeight(p.getMinWeight())
                .maxWeight(p.getMaxWeight())
                .pageId(p.getPage().getId())
                .pageName(p.getPage().getPageName())
                .imageServerId(p.getImageServer() != null ? p.getImageServer().getId() : null)
                .hashtags(p.getHashtags().stream()
                        .map(HashtagServiceImpl::toDtoStatic)
                        .collect(Collectors.toSet()))
                .build();
    }
}