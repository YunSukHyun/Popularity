package com.example.popularity.repository;

import com.example.popularity.model.Vote;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.NonNull;

import java.time.Instant;
import java.util.List;

public interface VoteRepository extends JpaRepository<Vote, Long> {
    @EntityGraph(attributePaths = {"participants"}) // Load participants eagerly
    @NonNull
    List<Vote> findByEndTimeAfter(Instant now);   // ongoing
    List<Vote> findByEndTimeBefore(Instant now);  // closed
}
