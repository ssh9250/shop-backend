package com.study.shop.domain.chat.exception;

import com.study.shop.domain.chat.entity.ChatRoomStatus;
import com.study.shop.global.exception.CustomException;
import com.study.shop.global.exception.ErrorCode;

public class InvalidChatException extends CustomException {
    private InvalidChatException(ErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }

    public static InvalidChatException notParticipant() {
        return new InvalidChatException(ErrorCode.CHAT_ACCESS_DENIED);
    }

    public static InvalidChatException onlySellerCanConfirm() {
        return new InvalidChatException(ErrorCode.CHAT_ONLY_SELLER_CAN_CONFIRM);
    }

    public static InvalidChatException roomNotOpen(ChatRoomStatus status) {
        return new InvalidChatException(ErrorCode.CHAT_ROOM_NOT_OPEN, status);
    }

    public static InvalidChatException selfChat() {
        return new InvalidChatException(ErrorCode.SELF_CHAT);
    }
}
