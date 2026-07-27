package com.example.popularity.service;

import com.example.popularity.dto.*;
import com.example.popularity.model.*;
import com.example.popularity.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VoteService {

    private final VoteRepository voteRepository;
    private final UsersRepository userRepository;
    private final CandidateRepository candidateRepository;
    private final FirebaseStorageService firebaseStorageService;
    private final VoteParticipantRepository voteParticipantRepository;
    private final ParticipantVoteRepository participantVoteRepository;

    @Transactional
    public Vote createVote(
            String title,
            Instant startTime,
            Instant endTime,
            VoteMethod voteMethod,
            MultipartFile icon,
            MultipartFile background,
            List<MultipartFile> candidateImages
    ) {
        try {
            FirebaseStorageService.UploadedFile uploadedIcon =
                    firebaseStorageService.uploadFile(icon, "vote/icon");

            FirebaseStorageService.UploadedFile uploadedBackground =
                    firebaseStorageService.uploadFile(background, "vote/background");

            Vote vote = new Vote();
            vote.setTitle(title);
            vote.setIconUrl(uploadedIcon.url());
            vote.setIconPath(uploadedIcon.path());
            vote.setBackgroundUrl(uploadedBackground.url());
            vote.setBackgroundPath(uploadedBackground.path());
            vote.setStartTime(startTime);
            vote.setEndTime(endTime);
            vote.setVoteMethod(voteMethod);

            List<Candidate> candidates = new ArrayList<>();

            for (MultipartFile file : candidateImages) {
                FirebaseStorageService.UploadedFile uploadedCandidate =
                        firebaseStorageService.uploadFile(file, "vote/candidate");

                Candidate candidate = new Candidate();

                String originalFilename = file.getOriginalFilename();
                String candidateName =
                        originalFilename != null && originalFilename.contains(".")
                                ? originalFilename.substring(0, originalFilename.lastIndexOf("."))
                                : originalFilename;

                candidate.setName(candidateName);
                candidate.setThumbnailUrl(uploadedCandidate.url());
                candidate.setThumbnailPath(uploadedCandidate.path());
                candidate.setVote(vote);

                candidates.add(candidate);
            }

            vote.setCandidates(candidates);
            vote.setParticipants(new ArrayList<>());

            return voteRepository.save(vote);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload files to Firebase.", e);
        }
    }

    public List<VoteListDTO> getVotes(String type) {
        Instant now = Instant.now();

        List<Vote> voteEntities;

        if ("ongoing".equalsIgnoreCase(type)) {
            voteEntities = voteRepository.findByEndTimeAfter(now);
        } else if ("closed".equalsIgnoreCase(type)) {
            voteEntities = voteRepository.findByEndTimeBefore(now);
        } else {
            voteEntities = voteRepository.findAll();
        }

        return voteEntities.stream()
                .map(vote -> {
                    VoteListDTO dto = new VoteListDTO();
                    dto.setId(vote.getId());
                    dto.setTitle(vote.getTitle());
                    dto.setIconUrl(vote.getIconUrl());
                    dto.setEndTime(vote.getEndTime());
                    dto.setParticipantCount(vote.getParticipants().size());
                    return dto;
                })
                .toList();
    }

    public VoteDetailDTO getVoteDetail(Long voteId, Long userId) {
        Vote vote = voteRepository.findById(voteId)
                .orElseThrow(() -> new EntityNotFoundException("Vote not found"));

        VoteDetailDTO dto = new VoteDetailDTO();
        dto.setTitle(vote.getTitle());
        dto.setBackgroundUrl(vote.getBackgroundUrl());
        dto.setEndTime(vote.getEndTime());
        dto.setVoteMethod(vote.getVoteMethod());

        List<CandidateDTO> candidateDTOs = vote.getCandidates().stream()
                .map(candidate -> {
                    CandidateDTO candidateDTO = new CandidateDTO();
                    candidateDTO.setId(candidate.getId());
                    candidateDTO.setName(candidate.getName());
                    candidateDTO.setThumbnailUrl(candidate.getThumbnailUrl());
                    return candidateDTO;
                })
                .toList();

        dto.setCandidates(candidateDTOs);

        dto.setAlreadyVoted(false);
        dto.setMySelections(List.of());

        if (userId != null) {
            VoteParticipant participant = vote.getParticipants().stream()
                    .filter(p -> p.getUser().getId().equals(userId))
                    .findFirst()
                    .orElse(null);

            if (participant != null) {
                dto.setAlreadyVoted(true);

                List<CandidateDTO> mySelections = participant.getVotes().stream()
                        .sorted((a, b) -> Integer.compare(b.getScore(), a.getScore()))
                        .map(pv -> {
                            Candidate candidate = pv.getCandidate();
                            CandidateDTO selected = new CandidateDTO();
                            selected.setId(candidate.getId());
                            selected.setName(candidate.getName());
                            selected.setThumbnailUrl(candidate.getThumbnailUrl());
                            return selected;
                        })
                        .toList();

                dto.setMySelections(mySelections);
            }
        }

        return dto;
    }

    @Transactional
    public void deleteVote(Long voteId) {
        Vote vote = voteRepository.findById(voteId)
                .orElseThrow(() -> new EntityNotFoundException("Vote not found"));

        firebaseStorageService.deleteFile(vote.getIconPath());
        firebaseStorageService.deleteFile(vote.getBackgroundPath());

        if (vote.getCandidates() != null) {
            vote.getCandidates().forEach(candidate ->
                    firebaseStorageService.deleteFile(candidate.getThumbnailPath())
            );
        }

        voteRepository.delete(vote);
    }

    @Transactional
    public void submitVote(VoteSubmitRequestDTO request, Long userId) {
        Vote vote = voteRepository.findById(request.getVoteId())
                .orElseThrow(() -> new EntityNotFoundException("Vote not found"));

        if (voteParticipantRepository.existsByVoteIdAndUserId(request.getVoteId(), userId)) {
            throw new IllegalStateException("User has already voted");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        VoteParticipant participant = new VoteParticipant();
        participant.setVote(vote);
        participant.setUser(user);
        participant.setVotedAt(Instant.now());

        VoteParticipant savedParticipant = voteParticipantRepository.save(participant);
        List<Long> candidateIds = request.getCandidateIds();
        List<Candidate> candidates = candidateRepository.findAllById(candidateIds);

        Map<Long, Candidate> candidateMap = candidates.stream().collect(Collectors.toMap(Candidate::getId, c -> c));
        List<ParticipantVote> participantVotes = new ArrayList<>();
        for(int i = 0; i < candidateIds.size(); i++) {
            Long candidateId = candidateIds.get(i);
            Candidate candidate = candidateMap.get(candidateId);

            if(candidate == null) {
                throw new EntityNotFoundException("Candidate not found");
            }
            if(!candidate.getVote().getId().equals(vote.getId())) {
                throw new IllegalArgumentException("Candidate does not belong this vote");
            }
            ParticipantVote pv = new ParticipantVote();
            pv.setCandidate(candidate);
            pv.setScore(calculateScore(vote.getVoteMethod(), i));
            pv.setParticipant(savedParticipant);
            participantVotes.add(pv);
        }

        participantVoteRepository.saveAll(participantVotes);
    }

    public List<VoteResultDTO> getVoteResults(Long voteId) {
        voteRepository.findById(voteId).orElseThrow(() -> new EntityNotFoundException("Vote not found"));
        return candidateRepository.findVoteResults(voteId);
    }
    private int calculateScore(VoteMethod method, int index) {
        return switch (method) {
            case SELECT1 -> index == 0 ? 1 : 0;
            case SELECT3 -> switch (index) {
                case 0 -> 3;
                case 1 -> 2;
                case 2 -> 1;
                default -> 0;
            };
            case SELECT6 -> switch (index) {
                case 0 -> 3;
                case 1, 2 -> 2;
                case 3, 4, 5 -> 1;
                default -> 0;
            };
        };
    }
}