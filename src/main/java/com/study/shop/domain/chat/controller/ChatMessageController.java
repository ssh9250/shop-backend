package com.study.shop.domain.chat.controller;

import com.study.shop.domain.chat.dto.ChatMessageRequest;
import com.study.shop.domain.chat.dto.ChatMessageResponse;
import com.study.shop.domain.chat.service.ChatMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ChatMessageController {

    private final ChatMessageService chatMessageService;
    private final SimpMessagingTemplate messagingTemplate;

    // 클라이언트는 /pub/chat/message 로 전송
    @MessageMapping("/chat/message")
    public void send(ChatMessageRequest request, Principal principal) {
        ChatMessageResponse response = chatMessageService.save(request, principal.getName());
        messagingTemplate.convertAndSend("/sub/chat/room/" + request.roomId(), response);
    }
}
