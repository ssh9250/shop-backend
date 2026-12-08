package com.study.shop.domain.chat.repository;

import com.study.shop.domain.chat.entity.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

    @Query("SELECT r FROM ChatRoom r WHERE (r.sender.id = :memberId OR r.receiver.id = :memberId)")
    List<ChatRoom> findAllByMemberId(@Param("memberId") Long memberId);

    @Query("SELECT r FROM ChatRoom r WHERE (r.sender.id = :senderId AND r.receiver.id = :receiverId) OR (r.sender.id = :receiverId AND r.receiver.id = :senderId)")
    Optional<ChatRoom> findByTwoMembers(@Param("senderId") Long senderId, @Param("receiverId") Long receiverId);
}
