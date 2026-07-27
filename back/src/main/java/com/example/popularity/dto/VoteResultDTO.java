package com.example.popularity.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class VoteResultDTO {
    private Long candidateId;
    private String candidateName;
    private String thumbnailUrl;
    private Long totalScore;
}
