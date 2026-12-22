package com.study.shop.domain.chat.service;

import com.study.shop.domain.Item.entity.Item;
import com.study.shop.domain.Item.exception.ItemNotFoundException;
import com.study.shop.domain.Item.repository.ItemRepository;
import com.study.shop.domain.chat.dto.ChatRoomCreateRequest;
import com.study.shop.domain.chat.dto.ChatRoomResponse;
import com.study.shop.domain.chat.entity.ChatRoom;
import com.study.shop.domain.chat.entity.ChatRoomStatus;
import com.study.shop.domain.chat.exception.ChatRoomNotFoundException;
import com.study.shop.domain.chat.exception.InvalidChatException;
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
    private final ItemRepository itemRepository;

    /**
     * 구매자가 상품 상세에서 채팅을 시작한다. 방은 (상품, 구매자)당 하나이며 판매자는 상품에서 결정된다.
     */
    public ChatRoomResponse createRoom(Long buyerId, ChatRoomCreateRequest request) {
        Item item = itemRepository.findItemByIdWithMember(request.itemId())
                .orElseThrow(() -> new ItemNotFoundException(request.itemId()));

        if (item.getSeller().getId().equals(buyerId)) {
            throw InvalidChatException.selfChat();
        }

        // 기존 대화는 상품 상태와 무관하게 이어서 볼 수 있어야 하므로 신규 생성 전에 조회
        return chatRoomRepository.findByItemIdAndBuyerId(item.getId(), buyerId)
                .map(ChatRoomResponse::from)
                .orElseGet(() -> {
                    item.validateChattable();
                    Member buyer = memberRepository.findById(buyerId)
                            .orElseThrow(() -> new MemberNotFoundException(buyerId));
                    ChatRoom room = chatRoomRepository.save(ChatRoom.of(item, buyer));
                    return ChatRoomResponse.from(room);
                });
    }

    /**
     * 판매자가 채팅방에서 '이 사람과 거래'를 눌러 거래를 확정한다.
     * 상품을 예약 상태로 바꾸고, 이 방은 RESERVED, 같은 상품의 다른 협의 중인 방은 CLOSED 처리한다.
     */
    public ChatRoomResponse confirmDeal(Long roomId, Long sellerId) {
        ChatRoom room = chatRoomRepository.findWithDetailsById(roomId)
                .orElseThrow(() -> new ChatRoomNotFoundException(roomId));

        if (!room.getSeller().getId().equals(sellerId)) {
            throw InvalidChatException.onlySellerCanConfirm();
        }

        // 판매자가 서로 다른 방에서 동시에 확정하는 경우를 막기 위해 상품 row 락
        Item item = itemRepository.findByIdWithLock(room.getItem().getId())
                .orElseThrow(() -> new ItemNotFoundException(room.getItem().getId()));

        item.reserve();
        room.confirmDeal();
        chatRoomRepository.findAllByItemIdAndStatus(item.getId(), ChatRoomStatus.OPEN)
                .forEach(ChatRoom::close);

        return ChatRoomResponse.from(room);
    }

    @Transactional(readOnly = true)
    public List<ChatRoomResponse> getRooms(Long memberId) {
        return chatRoomRepository.findAllByMemberId(memberId)
                .stream()
                .map(ChatRoomResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ChatRoomResponse getRoom(Long roomId, Long memberId) {
        ChatRoom room = chatRoomRepository.findWithDetailsById(roomId)
                .orElseThrow(() -> new ChatRoomNotFoundException(roomId));
        room.validateParticipant(memberId);
        return ChatRoomResponse.from(room);
    }

    /** 웹소켓 구독 등 방 존재/참여 여부만 확인할 때 사용 */
    @Transactional(readOnly = true)
    public void validateParticipant(Long roomId, Long memberId) {
        chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ChatRoomNotFoundException(roomId))
                .validateParticipant(memberId);
    }
}
