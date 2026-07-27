package com.example.popularity.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class Vote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    // URL for frontend display
    private String iconUrl;

    // Firebase Storage path for backend delete
    private String iconPath;

    // URL for frontend display
    private String backgroundUrl;

    // Firebase Storage path for backend delete
    private String backgroundPath;
    private Instant startTime;
    private Instant endTime;

    @Enumerated(EnumType.STRING)
    private VoteMethod voteMethod;

    @OneToMany(mappedBy = "vote", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference // ✅ Prevents circular reference
    private List<Candidate> candidates;

    @OneToMany(mappedBy = "vote", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VoteParticipant> participants = new ArrayList<>();
}
