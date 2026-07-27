package com.example.popularity.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class VoteSubmitRequestDTO {
    private Long voteId;
    private Long userId;
    private List<Long> candidateIds; // Ordered list of selected candidates
}
