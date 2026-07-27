package com.example.popularity.dto;

import com.example.popularity.model.VoteMethod;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
public class VoteDetailDTO {
    private String title;
    private String backgroundUrl;
    private Instant endTime;
    private VoteMethod voteMethod;
    private List<CandidateDTO> candidates;

    private boolean alreadyVoted;
    private List<CandidateDTO> mySelections;
}