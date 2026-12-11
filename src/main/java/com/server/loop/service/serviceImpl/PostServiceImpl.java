package com.server.loop.service.serviceImpl;

import com.server.loop.dto.requestDto.PostRequestDto;
import com.server.loop.dto.responseDto.PostResponseDto;
import com.server.loop.models.*;
import com.server.loop.repositories.HashtagRepository;
import com.server.loop.repositories.ImageServerRepository;
import com.server.loop.repositories.PostRepository;
import com.server.loop.repositories.UserRepository;
import com.server.loop.service.PostService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Transactional
public class PostServiceImpl implements PostService {
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final ImageServerRepository imageServerRepository;
    private final HashtagRepository hashtagRepository;
    private final ModelMapper modelMapper;

    @Override
    public PostResponseDto createPost(PostRequestDto postRequestDto) {
        User user = userRepository.findById(postRequestDto.getUserId()).orElseThrow(() ->
                new EntityNotFoundException("User not found")
        );
        ImageServer imageServer = imageServerRepository.findById(postRequestDto.getImageServerId()).orElseThrow(() ->
                new EntityNotFoundException("Image Sever not found")
        );

//        List<Hashtag> hashtagList = hashtagRepository
//                .findAllById(postRequestDto.getHashtagIds());
//
//        if (hashtagList.size() != postRequestDto.getHashtagIds().size()) {
//            throw new EntityNotFoundException("One or more hashtags not found");
//        }
//        Set<Hashtag> hashtags = new HashSet<>(hashtagList);

        Post post = new Post();

        post.setTitle(postRequestDto.getTitle().trim());
        post.setDescription(postRequestDto.getDescription());
        post.setLongString(postRequestDto.getLongString());
        post.setUser(user);
        post.setImageServer(imageServer);
//        post.setHashtags(hashtags);

        Post savedPost = postRepository.save(post);
        return toResponseDto(savedPost);
    }

    @Override
    public PostResponseDto getPostById(Long postId) {
        Post post = postRepository.findById(postId).orElseThrow(() ->
                new EntityNotFoundException("Post not found")
        );
        return toResponseDto(post);
    }

    @Override
    public List<PostResponseDto> getAllPosts() {
        return postRepository.findAll()
                .stream()
                .map(post -> modelMapper.map(post, PostResponseDto.class))
                .toList();
    }

    @Override
    public List<PostResponseDto> getPostsByUserId(Long userId) {

        if (!userRepository.existsById(userId)){
            throw new EntityNotFoundException("User not found");
        }
        return postRepository.findByUser_Id(userId)
                .stream()
                .map(this::toResponseDto)
                .toList();

    }

    @Override
    public List<PostResponseDto> getPostsByHashtagId(Long hashtagId) {
        if (!hashtagRepository.existsById(hashtagId)){
            throw new EntityNotFoundException("Hashtag not found");
        }
        return postRepository.findByHashtags_Id(hashtagId)
                .stream()
                .map(post -> modelMapper.map(post, PostResponseDto.class))
                .toList();

    }

    @Override
    public PostResponseDto updatePost(Long postId, PostRequestDto requestDto) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Post not found")
                );

        if (!post.getUser().getId().equals(requestDto.getUserId())) {
            throw new IllegalStateException(
                    "You cannot change the owner of this post"
            );
        }
        // Find ImageServer
        ImageServer imageServer = imageServerRepository
                .findById(requestDto.getImageServerId())
                .orElseThrow(() ->
                        new EntityNotFoundException("ImageServer not found")
                );

        // Find hashtags
//        List<Hashtag> hashtagList = hashtagRepository
//                .findAllById(requestDto.getHashtagIds());

        // Check whether all hashtags exist
//        if (hashtagList.size() != requestDto.getHashtagIds().size()) {
//            throw new EntityNotFoundException(
//                    "One or more hashtags not found"
//            );
//        }

//        Set<Hashtag> hashtags = new HashSet<>(hashtagList);

        // Update Post fields
        post.setTitle(requestDto.getTitle().trim());
        post.setDescription(requestDto.getDescription());
        post.setLongString(requestDto.getLongString());
        post.setImageServer(imageServer);
//        post.setHashtags(hashtags);

        // Save updated Post
        Post updatedPost = postRepository.save(post);

        return toResponseDto(updatedPost);
    }

    @Override
    public void deletePost(Long postId) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Post not found")
                );

        postRepository.delete(post);
    }


    private PostResponseDto toResponseDto(Post post) {

        Set<Long> hashtagIds = post.getHashtags()
                .stream()
                .map(Hashtag::getId)
                .collect(Collectors.toSet());

        PostResponseDto response = modelMapper.map(post, PostResponseDto.class);

        response.setPostId(post.getId());

        response.setTitle(post.getTitle());
        response.setDescription(post.getDescription());
        response.setLongString(post.getLongString());
        response.setUserId(post.getUser().getId());
        response.setImageServerId(post.getImageServer().getId());
//        response.setHashtagIds(hashtagIds);

        return response;

    }
}
