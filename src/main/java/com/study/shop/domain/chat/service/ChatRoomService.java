package com.study.shop.domain.chat.service;

import com.study.shop.domain.chat.dto.ChatRoomCreateRequest;
import com.study.shop.domain.chat.dto.ChatRoomResponse;
import com.study.shop.domain.chat.entity.ChatRoom;
import com.study.shop.domain.chat.exception.ChatRoomNotFoundException;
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
public class ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;
    private final MemberRepository memberRepository;

    public ChatRoomResponse createRoom(Long senderId, ChatRoomCreateRequest request) {
        Member sender = memberRepository.findById(senderId)
                .orElseThrow(() -> new MemberNotFoundException(senderId));
        Member receiver = memberRepository.findById(request.receiverId())
                .orElseThrow(() -> new MemberNotFoundException(request.receiverId()));

        return chatRoomRepository.findByTwoMembers(senderId, request.receiverId())
                .map(ChatRoomResponse::from)
                .orElseGet(() -> {
                    ChatRoom room = chatRoomRepository.save(ChatRoom.of(sender, receiver));
                    return ChatRoomResponse.from(room);
                });
    }

    @Transactional(readOnly = true)
    public List<ChatRoomResponse> getRooms(Long memberId) {
        return chatRoomRepository.findAllByMemberId(memberId)
                .stream()
                .map(ChatRoomResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ChatRoomResponse getRoom(Long roomId) {
        return chatRoomRepository.findById(roomId)
                .map(ChatRoomResponse::from)
                .orElseThrow(() -> new ChatRoomNotFoundException(roomId));
    }
}
