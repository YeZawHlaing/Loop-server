package com.server.loop.service.serviceImpl;

import com.server.loop.common.exception.ResourceNotFoundException;
import com.server.loop.dto.requestDto.VoteRequestDto;
import com.server.loop.dto.responseDto.VoteResponseDto;
import com.server.loop.service.VoteService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import com.server.loop.models.TrendingOutfit;
import com.server.loop.models.User;
import com.server.loop.models.Vote;
import com.server.loop.repositories.TrendingOutfitRepository;
import com.server.loop.repositories.UserRepository;
import com.server.loop.repositories.VoteRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class VoteServiceImpl implements VoteService {

    private final VoteRepository voteRepository;
    private final UserRepository userRepository;
    private final TrendingOutfitRepository trendingOutfitRepository;

    @Override
    @Transactional
    public VoteResponseDto castOrUpdateVote(Long userId, VoteRequestDto request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        TrendingOutfit outfit = trendingOutfitRepository.findById(request.getTrendingOutfitId())
                .orElseThrow(() -> new ResourceNotFoundException("TrendingOutfit not found: " + request.getTrendingOutfitId()));

        Vote vote = voteRepository.findByUserIdAndTrendingOutfitId(userId, outfit.getId())
                .orElseGet(() -> Vote.builder()
                        .user(user)
                        .trendingOutfit(outfit)
                        .build());

        vote.setVoteType(request.getVoteType());
        Vote saved = voteRepository.save(vote);

        int totalVotes = voteRepository.countByTrendingOutfitId(outfit.getId());
        outfit.setTrendingScore((double) totalVotes);
        trendingOutfitRepository.save(outfit);

        return VoteResponseDto.builder()
                .id(saved.getId())
                .voteType(saved.getVoteType())
                .userId(userId)
                .trendingOutfitId(outfit.getId())
                .totalVotesForOutfit(totalVotes)
                .build();
    }

    @Override
    @Transactional
    public void removeVote(Long userId, Long trendingOutfitId) {
        Vote vote = voteRepository.findByUserIdAndTrendingOutfitId(userId, trendingOutfitId)
                .orElseThrow(() -> new ResourceNotFoundException("Vote not found for user " + userId + " and outfit " + trendingOutfitId));
        voteRepository.delete(vote);

        TrendingOutfit outfit = trendingOutfitRepository.findById(trendingOutfitId)
                .orElseThrow(() -> new ResourceNotFoundException("TrendingOutfit not found: " + trendingOutfitId));
        outfit.setTrendingScore((double) voteRepository.countByTrendingOutfitId(trendingOutfitId));
        trendingOutfitRepository.save(outfit);
    }
}