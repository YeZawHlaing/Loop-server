package com.server.loop.service.serviceImpl;


import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.server.loop.common.exception.ResourceNotFoundException;
import com.server.loop.dto.requestDto.ImageServerRequestDto;
import com.server.loop.dto.responseDto.ImageServerResponseDto;
import com.server.loop.models.ImageServer;
import com.server.loop.models.User;
import com.server.loop.repositories.ImageServerRepository;
import com.server.loop.repositories.UserRepository;
import com.server.loop.service.ImageServerService;
import com.server.loop.service.R2StorageService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ImageServerServiceImpl implements ImageServerService {

    private final ImageServerRepository imageServerRepository;
    private final UserRepository userRepository;
    private final R2StorageService r2StorageService;

    @Value("${r2.bucket-name}")
    private String defaultBucketName;

    @Override
    @Transactional
    public ImageServerResponseDto upload(List<MultipartFile> files, ImageServerRequestDto request) {
        String folder = resolveFolder(request != null ? request.getFolder() : null);
        String bucket = (request != null && request.getStorageBucket() != null && !request.getStorageBucket().isBlank())
                ? request.getStorageBucket()
                : defaultBucketName;

        User uploader = null;
        if (request != null && request.getUploadedByUserId() != null) {
            uploader = userRepository.findById(request.getUploadedByUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.getUploadedByUserId()));
        }

        List<String> urls = new ArrayList<>();
        if (request != null && request.getKeepImageUrls() != null) {
            urls.addAll(request.getKeepImageUrls());
        }

        if (files != null) {
            for (MultipartFile file : files) {
                if (file != null && !file.isEmpty()) {
                    urls.add(r2StorageService.uploadImage(file, folder));
                }
            }
        }

        ImageServer entity = ImageServer.builder()
                .storageBucket(bucket)
                .imageUrls(urls)
                .uploadedBy(uploader)
                .build();
        entity.syncSlotColumns();

        return toDto(imageServerRepository.save(entity));
    }

    @Override
    public ImageServerResponseDto getById(Long id) {
        return toDto(findById(id));
    }

    @Override
    public List<ImageServerResponseDto> getAll() {
        return imageServerRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public ImageServerResponseDto appendImages(Long id, List<MultipartFile> files, String folder) {
        ImageServer entity = findById(id);
        String targetFolder = resolveFolder(folder);

        if (files != null) {
            for (MultipartFile file : files) {
                if (file != null && !file.isEmpty()) {
                    entity.getImageUrls().add(r2StorageService.uploadImage(file, targetFolder));
                }
            }
        }
        entity.syncSlotColumns();
        return toDto(imageServerRepository.save(entity));
    }

    @Override
    @Transactional
    public ImageServerResponseDto deleteImageUrl(Long id, String imageUrl) {
        ImageServer entity = findById(id);
        boolean removed = entity.getImageUrls().removeIf(url -> url.equals(imageUrl));
        if (removed) {
            r2StorageService.deleteByUrl(imageUrl);
            entity.syncSlotColumns();
            entity = imageServerRepository.save(entity);
        }
        return toDto(entity);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        ImageServer entity = findById(id);
        for (String url : new ArrayList<>(entity.getImageUrls())) {
            r2StorageService.deleteByUrl(url);
        }
        imageServerRepository.delete(entity);
    }

    private ImageServer findById(Long id) {
        return imageServerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ImageServer not found: " + id));
    }

    private String resolveFolder(String folder) {
        return (folder == null || folder.isBlank()) ? "loop" : folder.trim();
    }

    private ImageServerResponseDto toDto(ImageServer entity) {
        return ImageServerResponseDto.builder()
                .id(entity.getId())
                .storageBucket(entity.getStorageBucket())
                .image1(entity.getImage1())
                .image2(entity.getImage2())
                .image3(entity.getImage3())
                .image4(entity.getImage4())
                .image5(entity.getImage5())
                .imageUrls(entity.getImageUrls() != null ? List.copyOf(entity.getImageUrls()) : List.of())
                .uploadedByUserId(entity.getUploadedBy() != null ? entity.getUploadedBy().getId() : null)
                .uploadedByUsername(entity.getUploadedBy() != null ? entity.getUploadedBy().getUsername() : null)
                .build();
    }
}