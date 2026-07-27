package com.example.popularity.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class VoteListDTO {
    private Long id;
    private String title;
    private String iconUrl;
    private Instant endTime;
    private int participantCount;
}
