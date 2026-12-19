package com.server.loop.service.serviceImpl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.server.loop.common.exception.ResourceNotFoundException;
import com.server.loop.dto.requestDto.PostRequestDto;
import com.server.loop.dto.responseDto.PostResponseDto;
import com.server.loop.models.Hashtag;
import com.server.loop.models.ImageServer;
import com.server.loop.models.Post;
import com.server.loop.models.Product;
import com.server.loop.models.User;
import com.server.loop.models.UserBodyMetrics;
import com.server.loop.repositories.HashtagRepository;
import com.server.loop.repositories.ImageServerRepository;
import com.server.loop.repositories.PostRepository;
import com.server.loop.repositories.ProductRepository;
import com.server.loop.repositories.UserBodyMetricsRepository;
import com.server.loop.repositories.UserRepository;
import com.server.loop.service.PostService;
import com.server.loop.service.R2StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final UserBodyMetricsRepository userBodyMetricsRepository;
    private final ProductRepository productRepository;
    private final HashtagRepository hashtagRepository;
    private final ImageServerRepository imageServerRepository;
    private final R2StorageService r2StorageService;

    @Override
    @Transactional
    public PostResponseDto create(Long userId, PostRequestDto request) {
        return create(userId, request, List.of());
    }

    @Transactional
    public PostResponseDto create(Long userId, PostRequestDto request, List<MultipartFile> imageFiles) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        Product sourceProduct = null;
        Set<Hashtag> hashtags = resolveHashtags(request.getHashtagIds());

        if (request.getSourceProductId() != null) {
            sourceProduct = productRepository.findById(request.getSourceProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + request.getSourceProductId()));
            if (sourceProduct.getHashtags() != null) {
                hashtags.addAll(sourceProduct.getHashtags());
            }
        }

        ImageServer imageServer = resolveImageServer(request.getImageServerId());
        if (imageFiles != null && !imageFiles.isEmpty()) {
            List<String> urls = imageFiles.stream()
                    .filter(f -> f != null && !f.isEmpty())
                    .map(f -> r2StorageService.uploadImage(f, "posts"))
                    .toList();
            ImageServer server = ImageServer.builder()
                    .imageUrls(new ArrayList<>(urls))
                    .uploadedBy(user)
                    .build();
            server.syncSlotColumns();
            imageServer = imageServerRepository.save(server);
        }

        Post post = Post.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .longString(request.getLongString())
                .user(user)
                .sourceProduct(sourceProduct)
                .imageServer(imageServer)
                .hashtags(hashtags)
                .build();
        return toDto(postRepository.save(post));
    }

    @Override
    public PostResponseDto getById(Long id) {
        return toDto(findPost(id));
    }

    @Override
    public List<PostResponseDto> getAll() {
        return postRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public Page<PostResponseDto> getExplorePosts(Long userId, Pageable pageable) {
        UserBodyMetrics metrics = userBodyMetricsRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Body metrics not found for user: " + userId));

        if (metrics.getHeight() == null || metrics.getWeight() == null) {
            return Page.empty(pageable);
        }

        return postRepository.findExplorePostsByBodyMetrics(
                metrics.getHeight(),
                metrics.getWeight(),
                pageable
        ).map(this::toDto);
    }

    @Override
    public Page<PostResponseDto> getRelatedPosts(Long postId, Long userId, Long hashtagId, Pageable pageable) {
        UserBodyMetrics metrics = userBodyMetricsRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Body metrics not found for user: " + userId));

        if (metrics.getHeight() == null || metrics.getWeight() == null) {
            return Page.empty(pageable);
        }

        return postRepository.findRelatedPostsByHashtagAndBodyMetrics(
                hashtagId,
                postId,
                metrics.getHeight(),
                metrics.getWeight(),
                pageable
        ).map(this::toDto);
    }

    @Override
    @Transactional
    public PostResponseDto update(Long id, PostRequestDto request) {
        Post post = findPost(id);
        post.setTitle(request.getTitle());
        post.setDescription(request.getDescription());
        post.setLongString(request.getLongString());
        post.setImageServer(resolveImageServer(request.getImageServerId()));

        if (request.getSourceProductId() != null) {
            post.setSourceProduct(productRepository.findById(request.getSourceProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + request.getSourceProductId())));
        }
        if (request.getHashtagIds() != null) {
            post.setHashtags(resolveHashtags(request.getHashtagIds()));
        }
        return toDto(postRepository.save(post));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        postRepository.delete(findPost(id));
    }

    private Post findPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found: " + id));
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

    private PostResponseDto toDto(Post p) {
        return PostResponseDto.builder()
                .id(p.getId())
                .title(p.getTitle())
                .description(p.getDescription())
                .longString(p.getLongString())
                .userId(p.getUser().getId())
                .username(p.getUser().getUsername())
                .sourceProductId(p.getSourceProduct() != null ? p.getSourceProduct().getId() : null)
                .sourceProductName(p.getSourceProduct() != null ? p.getSourceProduct().getProductName() : null)
                .imageServerId(p.getImageServer() != null ? p.getImageServer().getId() : null)
                .hashtags(p.getHashtags().stream()
                        .map(HashtagServiceImpl::toDtoStatic)
                        .collect(Collectors.toSet()))
                .likeCount(p.getLikes() != null ? p.getLikes().size() : 0)
                .commentCount(p.getComments() != null ? p.getComments().size() : 0)
                .build();
    }
}