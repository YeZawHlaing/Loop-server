
package com.server.loop.service.serviceImpl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.server.loop.common.constant.Status;
import com.server.loop.dto.requestDto.VoteRequestDto;
import com.server.loop.dto.responseDto.VoteResponseDto;
import com.server.loop.models.TrendingOutfit;
import com.server.loop.models.User;
import com.server.loop.models.Vote;
import com.server.loop.repositories.TrendingOutfitRepository;
import com.server.loop.repositories.UserRepository; 
import com.server.loop.repositories.VoteRepository;
import com.server.loop.service.VoteService;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class VoteServiceImpl implements VoteService {

    private final VoteRepository voteRepository;
    private final UserRepository userRepository;
    private final TrendingOutfitRepository trendingOutfitRepository;

    // Create Vote
    @Override
    public VoteResponseDto createVote(VoteRequestDto requestDto) {

        // Check whether the user exists
        User user = userRepository.findById(requestDto.getUserId())
                .filter(u -> u.getStatus() != Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User not found"));

        // Check whether the trending outfit exists
        TrendingOutfit trendingOutfit = trendingOutfitRepository
                .findById(requestDto.getTrendingOutfitId())
                .filter(t -> t.getStatus() != Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Trending outfit not found"));

        // Check duplicate vote
        boolean alreadyVoted = voteRepository
                .existsByUserIdAndTrendingOutfitIdAndStatusNot(
                        user.getId(),
                        trendingOutfit.getId(),
                        Status.INACTIVE);

        if (alreadyVoted) {
            throw new IllegalArgumentException(
                    "You have already voted for this trending outfit");
        }

        Vote vote = new Vote();
        vote.setVoteType(requestDto.getVoteType());
        vote.setUser(user);
        vote.setTrendingOutfit(trendingOutfit);
        vote.setStatus(Status.ACTIVE);

        Vote savedVote = voteRepository.save(vote);

        return mapToResponseDto(savedVote);
    }

    // Get All Votes
    @Override
    @Transactional(readOnly = true)
    public List<VoteResponseDto> getAllVotes() {

        return voteRepository
                .findAllByStatusNotOrderByIdAsc(Status.INACTIVE)
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    // Get Vote By ID
    @Override
    @Transactional(readOnly = true)
    public VoteResponseDto getVoteById(Long id) {

        Vote vote = voteRepository
                .findByIdAndStatusNot(id, Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Vote not found"));

        return mapToResponseDto(vote);
    }

    // Update Vote
    @Override
    public VoteResponseDto updateVote(Long id, VoteRequestDto requestDto) {

        Vote vote = voteRepository
                .findByIdAndStatusNot(id, Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Vote not found"));

        // Only update vote type
        // Keep the original user and trending outfit
        vote.setVoteType(requestDto.getVoteType());

        Vote updatedVote = voteRepository.save(vote);

        return mapToResponseDto(updatedVote);
    }

    // Soft Delete Vote
    @Override
    public void deleteVote(Long id) {

        Vote vote = voteRepository
                .findByIdAndStatusNot(id, Status.INACTIVE)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Vote not found"));

        vote.setStatus(Status.INACTIVE);

        voteRepository.save(vote);
    }

    // Convert Entity to Response DTO
    private VoteResponseDto mapToResponseDto(Vote vote) {

        return VoteResponseDto.builder()
                .id(vote.getId())
                .voteType(vote.getVoteType())
                .userId(vote.getUser().getId())
                .trendingOutfitId(vote.getTrendingOutfit().getId())
                .status(vote.getStatus())
                .build();
    }
}