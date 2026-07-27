package com.example.popularity.controller;

import com.example.popularity.dto.VoteDetailDTO;
import com.example.popularity.dto.VoteListDTO;
import com.example.popularity.dto.VoteResultDTO;
import com.example.popularity.dto.VoteSubmitRequestDTO;
import com.example.popularity.model.Vote;
import com.example.popularity.model.VoteMethod;
import com.example.popularity.repository.UsersRepository;
import com.example.popularity.service.VoteService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/vote")
@RequiredArgsConstructor
public class VoteController {

    private final VoteService voteService;
    private final UsersRepository userRepository;

    @PostMapping(value = "/new", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Vote> createVote(
            @RequestParam("title") String title,
            @RequestParam("startTime") String startTime,
            @RequestParam("endTime") String endTime,
            @RequestParam("voteMethod") VoteMethod voteMethod,
            @RequestPart("icon") MultipartFile icon,
            @RequestPart("background") MultipartFile background,
            @RequestPart("candidateImages") List<MultipartFile> candidateImages
    ) {
        Vote createdVote = voteService.createVote(
                title,
                Instant.parse(startTime),
                Instant.parse(endTime),
                voteMethod,
                icon,
                background,
                candidateImages
        );

        return ResponseEntity.ok(createdVote);
    }

    @GetMapping("/list")
    public ResponseEntity<List<VoteListDTO>> getVotes(@RequestParam(required = false) String type) {
        return ResponseEntity.ok(voteService.getVotes(type));
    }

    @GetMapping("/detail/{id}")
    public ResponseEntity<VoteDetailDTO> getVote(@PathVariable Long id, Authentication authentication) {
        Long userId = null;
        if(authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();

            userId = userRepository.findByEmail(email)
                    .orElseThrow(() -> new EntityNotFoundException("User not found"))
                    .getId();
        }

        return ResponseEntity.ok(voteService.getVoteDetail(id, userId));
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteVote(@PathVariable Long id) {
        voteService.deleteVote(id);
        return ResponseEntity.ok("Vote deleted successfully.");
    }

    @PostMapping("/submit")
    public ResponseEntity<String> submitVote(@RequestBody VoteSubmitRequestDTO request,
                                             Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }

        String email = authentication.getName();

        Long userId = userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found"))
                .getId();

        voteService.submitVote(request, userId);
        return ResponseEntity.ok("Vote submitted successfully.");
    }

    @GetMapping("/result/{voteId}")
    public ResponseEntity<List<VoteResultDTO>> getVoteResult(@PathVariable Long voteId) {
        return ResponseEntity.ok(voteService.getVoteResults(voteId));
    }
}