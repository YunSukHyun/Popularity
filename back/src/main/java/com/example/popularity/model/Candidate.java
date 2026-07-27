package com.example.popularity.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter

public class Candidate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    // URL used by frontend to show image
    private String thumbnailUrl;

    // Firebase Storage path used by backend to delete file
    private String thumbnailPath;

    @ManyToOne
    @JoinColumn(name = "vote_id")
    @JsonBackReference // ✅ Prevents infinite recursion

    private Vote vote;
}
