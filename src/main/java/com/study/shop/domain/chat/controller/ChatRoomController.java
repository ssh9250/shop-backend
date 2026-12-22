package com.study.shop.domain.chat.controller;

import com.study.shop.domain.chat.dto.ChatMessageResponse;
import com.study.shop.domain.chat.dto.ChatRoomCreateRequest;
import com.study.shop.domain.chat.dto.ChatRoomResponse;
import com.study.shop.domain.chat.service.ChatMessageService;
import com.study.shop.domain.chat.service.ChatRoomService;
import com.study.shop.global.response.ApiResponse;
import com.study.shop.security.auth.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat/rooms")
@RequiredArgsConstructor
public class ChatRoomController {

    private final ChatRoomService chatRoomService;
    private final ChatMessageService chatMessageService;

    @PostMapping
    public ResponseEntity<ApiResponse<ChatRoomResponse>> createRoom(
            @Valid @RequestBody ChatRoomCreateRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(chatRoomService.createRoom(userDetails.getMemberId(), request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ChatRoomResponse>>> getRooms(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(chatRoomService.getRooms(userDetails.getMemberId())));
    }

    @GetMapping("/{roomId}")
    public ResponseEntity<ApiResponse<ChatRoomResponse>> getRoom(
            @PathVariable Long roomId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(chatRoomService.getRoom(roomId, userDetails.getMemberId())));
    }

    @PostMapping("/{roomId}/confirm")
    public ResponseEntity<ApiResponse<ChatRoomResponse>> confirmDeal(
            @PathVariable Long roomId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(chatRoomService.confirmDeal(roomId, userDetails.getMemberId())));
    }

    @GetMapping("/{roomId}/messages")
    public ResponseEntity<ApiResponse<List<ChatMessageResponse>>> getMessages(
            @PathVariable Long roomId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(ApiResponse.success(chatMessageService.getMessages(roomId, userDetails.getMemberId())));
    }
}
