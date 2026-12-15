package com.server.loop.service.serviceImpl;

import com.server.loop.dto.requestDto.ImageServerRequestDto;
import com.server.loop.dto.responseDto.ImageServerResponseDto;
import com.server.loop.models.ImageServer;
import com.server.loop.models.User;
import com.server.loop.repositories.ImageServerRepository;
import com.server.loop.repositories.UserRepository;
import com.server.loop.service.ImageServerService;
import com.server.loop.service.R2StorageService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ImageServerServiceImpl implements ImageServerService {

    private final ImageServerRepository imageServerRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final R2StorageService r2StorageService;
    private static final String IMAGE_FOLDER = "images";

    @Override
    public ImageServerResponseDto createImageServer(ImageServerRequestDto dto, List<MultipartFile> images) {

        User user = userRepository.findById(dto.getUploadedByUserId()).orElseThrow(() ->
                new EntityNotFoundException("User not found")
        );

        // Upload images to R2
        List<String> uploadedImageUrls = uploadImages(images);

        // Create ImageServer entity
        ImageServer imageServer = new ImageServer();

        imageServer.setStorageBucket(dto.getStorageBucket());
        imageServer.setUploadedBy(user);

        setImageFields(imageServer, uploadedImageUrls);

        // Save ImageServer
        ImageServer savedImageServer =
                imageServerRepository.save(imageServer);

        return toResponseDto(savedImageServer);

    }

    // Get ImageServer By ID
    @Override
    public ImageServerResponseDto getImageServerById(Long imageServerId) {

        ImageServer imageServer = imageServerRepository.findById(imageServerId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Image server not found")
                );

        return toResponseDto(imageServer);
    }

    // Get All ImageServers
    @Override
    public List<ImageServerResponseDto> getAllImageServers() {

        return imageServerRepository.findAll()
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    // Get ImageServers By User ID
    @Override
    public List<ImageServerResponseDto> getImageServersByUserId(Long userId) {

        return imageServerRepository.findByUploadedBy_Id(userId)
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    // Update ImageServer
    @Override
    public ImageServerResponseDto updateImageServer(
            Long imageServerId,
            ImageServerRequestDto dto,
            List<MultipartFile> images
    ) {

        // Find existing ImageServer
        ImageServer imageServer = imageServerRepository.findById(imageServerId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Image server not found")
                );

        imageServer.setStorageBucket(dto.getStorageBucket());

        // Replace images only if new images are provided
        if (images != null && !images.isEmpty()) {

            // Upload new images first
            List<String> newImageUrls = uploadImages(images);

            // Keep old URLs for deletion after successful database save
            List<String> oldImageUrls = getAllImageUrls(imageServer);

            // Update image fields
            setImageFields(imageServer, newImageUrls);

            // Save updated ImageServer
            ImageServer updatedImageServer =
                    imageServerRepository.save(imageServer);

            // Delete old images from R2
            deleteImages(oldImageUrls);

            return toResponseDto(updatedImageServer);
        }

        ImageServer updatedImageServer =
                imageServerRepository.save(imageServer);

        return toResponseDto(updatedImageServer);
    }

    @Override
    public void deleteImageServer(Long imageServerId) {

        ImageServer imageServer = imageServerRepository.findById(imageServerId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Image server not found")
                );

        // Delete images from R2
        deleteImages(getAllImageUrls(imageServer));

        // Delete ImageServer from database
        imageServerRepository.delete(imageServer);
    }

    // Upload images to R2
    private List<String> uploadImages(List<MultipartFile> images) {

        List<String> uploadedUrls = new ArrayList<>();

        if (images == null || images.isEmpty()) {
            return uploadedUrls;
        }

        for (MultipartFile image : images) {

            if (image != null && !image.isEmpty()) {

                String imageUrl = r2StorageService.uploadImage(
                        image,
                        IMAGE_FOLDER
                );

                uploadedUrls.add(imageUrl);
            }
        }

        return uploadedUrls;
    }

    // Set uploaded URLs into entity fields
    private void setImageFields(
            ImageServer imageServer,
            List<String> imageUrls
    ) {

        imageServer.setImage1(null);
        imageServer.setImage2(null);
        imageServer.setImage3(null);
        imageServer.setImage4(null);
        imageServer.setImage5(null);

        imageServer.setImageUrls(new ArrayList<>());

        if (imageUrls.size() > 0) imageServer.setImage1(imageUrls.get(0));
        if (imageUrls.size() > 1) imageServer.setImage2(imageUrls.get(1));
        if (imageUrls.size() > 2) imageServer.setImage3(imageUrls.get(2));
        if (imageUrls.size() > 3) imageServer.setImage4(imageUrls.get(3));
        if (imageUrls.size() > 4) imageServer.setImage5(imageUrls.get(4));

        if (imageUrls.size() > 5) {
            imageServer.setImageUrls(
                    new ArrayList<>(imageUrls.subList(5, imageUrls.size()))
            );
        }
    }

    // Get all image URLs from entity
    private List<String> getAllImageUrls(ImageServer imageServer) {

        List<String> urls = new ArrayList<>();

        if (imageServer.getImage1() != null) urls.add(imageServer.getImage1());
        if (imageServer.getImage2() != null) urls.add(imageServer.getImage2());
        if (imageServer.getImage3() != null) urls.add(imageServer.getImage3());
        if (imageServer.getImage4() != null) urls.add(imageServer.getImage4());
        if (imageServer.getImage5() != null) urls.add(imageServer.getImage5());

        if (imageServer.getImageUrls() != null) {
            urls.addAll(imageServer.getImageUrls());
        }

        return urls;
    }

    // Delete images from R2
    private void deleteImages(List<String> imageUrls) {

        for (String imageUrl : imageUrls) {

            if (imageUrl != null && !imageUrl.isBlank()) {
                r2StorageService.deleteByUrl(imageUrl);
            }
        }
    }

    // Map Entity to Response DTO
    private ImageServerResponseDto toResponseDto(ImageServer imageServer) {

        ImageServerResponseDto response =
                modelMapper.map(imageServer, ImageServerResponseDto.class);

        response.setImageServerId(imageServer.getId());

        response.setUploadedByUserId(
                imageServer.getUploadedBy() != null
                        ? imageServer.getUploadedBy().getId()
                        : null
        );

        return response;
    }
}
