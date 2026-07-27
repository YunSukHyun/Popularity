package com.example.popularity.repository;

import com.example.popularity.model.ParticipantVote;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipantVoteRepository extends JpaRepository<ParticipantVote, Long> {
}