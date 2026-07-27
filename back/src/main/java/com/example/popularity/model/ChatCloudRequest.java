package com.example.popularity.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatCloudRequest {
    private String pageId;
    private String userId;
    private String nickname;
    private String text;
}
