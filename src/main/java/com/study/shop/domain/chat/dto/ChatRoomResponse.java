package com.study.shop.domain.chat.dto;

import com.study.shop.domain.chat.entity.ChatRoom;
import com.study.shop.domain.chat.entity.ChatRoomStatus;
import com.study.shop.global.enums.ItemStatus;

import java.time.LocalDateTime;

public record ChatRoomResponse(
        Long roomId,
        Long itemId,
        String itemName,
        ItemStatus itemStatus,
        Long buyerId,
        String buyerNickname,
        Long sellerId,
        String sellerNickname,
        ChatRoomStatus status,
        LocalDateTime createdAt
) {
    public static ChatRoomResponse from(ChatRoom room) {
        return new ChatRoomResponse(
                room.getId(),
                room.getItem().getId(),
                room.getItem().getName(),
                room.getItem().getItemStatus(),
                room.getBuyer().getId(),
                room.getBuyer().getNickname(),
                room.getSeller().getId(),
                room.getSeller().getNickname(),
                room.getStatus(),
                room.getCreatedAt()
        );
    }
}
