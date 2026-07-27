package com.example.popularity.repository;

import com.example.popularity.model.VoteParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VoteParticipantRepository extends JpaRepository<VoteParticipant, Long> {
    boolean existsByVoteIdAndUserId(Long voteId, Long userId);

    Optional<VoteParticipant> findByVoteIdAndUserId(Long voteId, Long userId);
}
