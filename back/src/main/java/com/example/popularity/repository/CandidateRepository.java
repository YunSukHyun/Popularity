package com.example.popularity.repository;

import com.example.popularity.dto.VoteResultDTO;
import com.example.popularity.model.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {
    @Query("""
        SELECT new com.example.popularity.dto.VoteResultDTO(
            c.id,
            c.name,
            c.thumbnailUrl,
            COALESCE(SUM(pv.score), 0L)
        )
        FROM Candidate c
        LEFT JOIN ParticipantVote pv ON pv.candidate.id = c.id
        WHERE c.vote.id = :voteId
        GROUP BY c.id, c.name, c.thumbnailUrl
        ORDER BY COALESCE(SUM(pv.score), 0L) DESC
""")
    List<VoteResultDTO> findVoteResults(@Param("voteId") Long voteId);

}
