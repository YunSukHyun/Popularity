package com.example.popularity.dto;

import com.example.popularity.model.VoteMethod;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
public class VoteRequestDTO {
    private String title;
    private String icon;
    private String background;
    private Instant startTime;
    private Instant endTime;
    private VoteMethod voteMethod;
    private List<CandidateDTO> candidates;
}
