package com.study.shop.domain.chat.repository;

import com.study.shop.domain.chat.entity.ChatRoom;
import com.study.shop.domain.chat.entity.ChatRoomStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

    @EntityGraph(attributePaths = {"item", "buyer", "seller"})
    @Query("SELECT r FROM ChatRoom r WHERE r.buyer.id = :memberId OR r.seller.id = :memberId ORDER BY r.createdAt DESC")
    List<ChatRoom> findAllByMemberId(@Param("memberId") Long memberId);

    @EntityGraph(attributePaths = {"item", "buyer", "seller"})
    Optional<ChatRoom> findWithDetailsById(Long id);

    List<ChatRoom> findAllByItemIdAndStatus(Long itemId, ChatRoomStatus status);

    @EntityGraph(attributePaths = {"item", "buyer", "seller"})
    Optional<ChatRoom> findByItemIdAndBuyerId(Long itemId, Long buyerId);
}
