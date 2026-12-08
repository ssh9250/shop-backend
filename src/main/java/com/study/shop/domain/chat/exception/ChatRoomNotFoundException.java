package com.study.shop.domain.chat.exception;

import com.study.shop.global.exception.CustomException;
import com.study.shop.global.exception.ErrorCode;

public class ChatRoomNotFoundException extends CustomException {
    public ChatRoomNotFoundException(Long id) {
        super(ErrorCode.CHAT_ROOM_NOT_FOUND);
    }
}
