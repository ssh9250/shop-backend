package com.study.shop.global.config;

import com.study.shop.domain.chat.exception.InvalidChatException;
import com.study.shop.domain.chat.service.ChatRoomService;
import com.study.shop.security.auth.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

import java.security.Principal;

/**
 * STOMP 인바운드 채널 검증.
 * - CONNECT / SUBSCRIBE 시 인증된 사용자(핸드셰이크 Principal)가 필요하다.
 * - /sub/chat/room/{roomId} 구독은 해당 채팅방 참여자(구매자/판매자)만 허용한다.
 * - 그 외 /sub/** 목적지는 허용하지 않는다.
 */
@Component
@RequiredArgsConstructor
public class StompChatAuthInterceptor implements ChannelInterceptor {

    private static final String ROOM_DESTINATION_PREFIX = "/sub/chat/room/";

    private final ChatRoomService chatRoomService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        StompCommand command = accessor.getCommand();
        if (command == StompCommand.CONNECT || command == StompCommand.SUBSCRIBE || command == StompCommand.SEND) {
            Long memberId = resolveMemberId(accessor.getUser());
            if (command == StompCommand.SUBSCRIBE) {
                validateSubscribe(accessor.getDestination(), memberId);
            }
        }
        return message;
    }

    private Long resolveMemberId(Principal user) {
        if (user instanceof UsernamePasswordAuthenticationToken auth
                && auth.getPrincipal() instanceof CustomUserDetails details) {
            return details.getMemberId();
        }
        throw InvalidChatException.notParticipant();
    }

    private void validateSubscribe(String destination, Long memberId) {
        if (destination == null || !destination.startsWith(ROOM_DESTINATION_PREFIX)) {
            throw InvalidChatException.notParticipant();
        }
        Long roomId;
        try {
            roomId = Long.valueOf(destination.substring(ROOM_DESTINATION_PREFIX.length()));
        } catch (NumberFormatException e) {
            throw InvalidChatException.notParticipant();
        }
        chatRoomService.validateParticipant(roomId, memberId);
    }
}
