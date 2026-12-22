package com.study.shop.domain.chat.entity;

import com.study.shop.domain.Item.entity.Item;
import com.study.shop.domain.chat.exception.InvalidChatException;
import com.study.shop.domain.member.entity.Member;
import com.study.shop.global.util.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * C2C 중고거래 채팅방. 채팅방은 (상품, 구매자) 조합당 하나이며 판매자는 상품의 판매자다.
 */
@Entity
@Table(
        uniqueConstraints = @UniqueConstraint(
                name = "uk_chat_room_item_buyer",
                columnNames = {"item_id", "buyer_id"}
        )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class ChatRoom extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", nullable = false)
    private Member buyer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private Member seller;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ChatRoomStatus status = ChatRoomStatus.OPEN;

    @OneToMany(mappedBy = "chatRoom", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ChatMessage> messages = new ArrayList<>();

    /**
     * 판매자는 상품에서 가져온다. 호출 전에 item.validateChattable()과 본인 상품 여부를 검증해야 한다.
     */
    public static ChatRoom of(Item item, Member buyer) {
        return ChatRoom.builder()
                .item(item)
                .buyer(buyer)
                .seller(item.getSeller())
                .build();
    }

    public void confirmDeal() {
        if (this.status != ChatRoomStatus.OPEN) {
            throw InvalidChatException.roomNotOpen(this.status);
        }
        this.status = ChatRoomStatus.RESERVED;
    }

    // 같은 상품의 다른 구매자와 거래가 확정되면 협의 중이던 방은 종료 처리
    public void close() {
        if (this.status == ChatRoomStatus.OPEN) {
            this.status = ChatRoomStatus.CLOSED;
        }
    }

    public boolean isParticipant(Long memberId) {
        return buyer.getId().equals(memberId) || seller.getId().equals(memberId);
    }

    public void validateParticipant(Long memberId) {
        if (!isParticipant(memberId)) {
            throw InvalidChatException.notParticipant();
        }
    }
}
