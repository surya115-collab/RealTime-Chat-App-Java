package com.chatapp.chat_backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class ChatMessage {
    private String sender;
    private String content;
    private String timeStamp;
    private MessageType type;

    public enum MessageType{
        CHAT,
        JOIN,
        LEAVE
    }
}
