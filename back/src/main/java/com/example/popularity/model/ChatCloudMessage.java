package com.example.popularity.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatCloudMessage {
    private String id;
    private String pageId;
    private String userId;
    private String nickname;
    private String text;
    private long createAt;
}
