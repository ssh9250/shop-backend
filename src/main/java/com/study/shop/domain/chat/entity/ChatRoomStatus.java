package com.study.shop.domain.chat.entity;

public enum ChatRoomStatus {
    OPEN,       // 협의 중
    RESERVED,   // 이 채팅방의 구매자와 거래 확정(상품 예약)
    CLOSED      // 다른 구매자와 거래가 확정되었거나 종료됨
}
