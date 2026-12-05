package com.server.loop.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.server.loop.dto.requestDto.VoteRequestDto;
import com.server.loop.dto.responseDto.VoteResponseDto;
import com.server.loop.service.VoteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/votes")
@RequiredArgsConstructor
public class VoteController {

    private final VoteService voteService;

    // Create Vote
    @PostMapping
    public ResponseEntity<VoteResponseDto> createVote(
            @Valid @RequestBody VoteRequestDto requestDto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(voteService.createVote(requestDto));
    }

    // Get All Votes
    @GetMapping
    public ResponseEntity<List<VoteResponseDto>> getAllVotes() {

        return ResponseEntity.ok(voteService.getAllVotes());
    }

    // Get Vote By ID
    @GetMapping("/{id}")
    public ResponseEntity<VoteResponseDto> getVoteById(
            @PathVariable Long id) {

        return ResponseEntity.ok(voteService.getVoteById(id));
    }

    // Update Vote
    @PutMapping("/{id}")
    public ResponseEntity<VoteResponseDto> updateVote(
            @PathVariable Long id,
            @Valid @RequestBody VoteRequestDto requestDto) {

        return ResponseEntity.ok(
                voteService.updateVote(id, requestDto));
    }

    // Delete Vote
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVote(
            @PathVariable Long id) {

        voteService.deleteVote(id);

        return ResponseEntity.noContent().build();
    }
}
