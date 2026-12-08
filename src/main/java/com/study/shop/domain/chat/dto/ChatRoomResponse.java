package com.study.shop.domain.chat.dto;

import com.study.shop.domain.chat.entity.ChatRoom;

import java.time.LocalDateTime;

public record ChatRoomResponse(
        Long roomId,
        Long senderId,
        String senderNickname,
        Long receiverId,
        String receiverNickname,
        LocalDateTime createdAt
) {
    public static ChatRoomResponse from(ChatRoom room) {
        return new ChatRoomResponse(
                room.getId(),
                room.getSender().getId(),
                room.getSender().getNickname(),
                room.getReceiver().getId(),
                room.getReceiver().getNickname(),
                room.getCreatedAt()
        );
    }
}
