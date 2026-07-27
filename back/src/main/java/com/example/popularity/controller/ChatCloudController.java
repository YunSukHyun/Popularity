package com.example.popularity.controller;

import com.example.popularity.model.ChatCloudMessage;
import com.example.popularity.model.ChatCloudRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.UUID;

@Slf4j
@Controller
public class ChatCloudController {
    private final SimpMessagingTemplate messagingTemplate;

    public ChatCloudController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/cloud/send")
    public void sendCloud(ChatCloudRequest request) {
        if(request.getPageId() == null || request.getPageId().isBlank()) return;
        if(request.getText() == null || request.getText().isBlank()) return;

        log.info("Received cloud message: {}",  request.getText());
        String text = request.getText().trim();
        if(text.length() > 80) {
            text = text.substring(0, 80);
        }

        ChatCloudMessage message = new ChatCloudMessage(
                UUID.randomUUID().toString(),
                request.getPageId(),
                request.getUserId(),
                request.getNickname() == null || request.getNickname().isBlank() ? "Anonymous" : request.getNickname(),
                text,
                System.currentTimeMillis()
        );
        messagingTemplate.convertAndSend("/topic/page" + request.getPageId(), message);
    }
}
