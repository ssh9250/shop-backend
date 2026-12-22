package com.study.shop.domain.chat.service;

import com.study.shop.domain.chat.dto.ChatMessageRequest;
import com.study.shop.domain.chat.dto.ChatMessageResponse;
import com.study.shop.domain.chat.entity.ChatMessage;
import com.study.shop.domain.chat.entity.ChatRoom;
import com.study.shop.domain.chat.exception.ChatRoomNotFoundException;
import com.study.shop.domain.chat.repository.ChatMessageRepository;
import com.study.shop.domain.chat.repository.ChatRoomRepository;
import com.study.shop.domain.member.entity.Member;
import com.study.shop.domain.member.exception.MemberNotFoundException;
import com.study.shop.domain.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final MemberRepository memberRepository;

    public ChatMessageResponse save(ChatMessageRequest request, String senderEmail) {
        ChatRoom chatRoom = chatRoomRepository.findById(request.roomId())
                .orElseThrow(() -> new ChatRoomNotFoundException(request.roomId()));
        Member sender = memberRepository.findMemberByEmail(senderEmail)
                .orElseThrow(() -> new MemberNotFoundException(senderEmail));
        chatRoom.validateParticipant(sender.getId());

        ChatMessage message = chatMessageRepository.save(ChatMessage.of(chatRoom, sender, request.content()));
        return ChatMessageResponse.from(message);
    }

    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getMessages(Long roomId, Long memberId) {
        chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ChatRoomNotFoundException(roomId))
                .validateParticipant(memberId);
        return chatMessageRepository.findByChatRoomIdOrderByCreatedAtAsc(roomId)
                .stream()
                .map(ChatMessageResponse::from)
                .toList();
    }
}
