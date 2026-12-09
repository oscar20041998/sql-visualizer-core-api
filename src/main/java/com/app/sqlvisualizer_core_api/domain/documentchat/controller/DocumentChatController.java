package com.app.sqlvisualizer_core_api.domain.documentchat.controller;

import com.app.sqlvisualizer_core_api.domain.documentchat.dto.DocumentChatDtos.*;
import com.app.sqlvisualizer_core_api.domain.documentchat.service.DocumentChatService;
import com.app.sqlvisualizer_core_api.domain.user.entity.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/document-chats")
@RequiredArgsConstructor
public class DocumentChatController {
    private final DocumentChatService service;

    @PostMapping
    public ResponseEntity<Conversation> create(@AuthenticationPrincipal User user, @Valid @RequestBody Question request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(user, request.question().trim()));
    }
    @PostMapping("/{id}/turns")
    public Conversation send(@AuthenticationPrincipal User user, @PathVariable UUID id, @Valid @RequestBody Question request) {
        return service.send(user, id, request.question().trim());
    }
    @GetMapping
    public ConversationPage list(@AuthenticationPrincipal User user, @RequestParam(defaultValue = "1") int page,
                                 @RequestParam(defaultValue = "50") int size) {
        return service.list(user, page, size);
    }
    @GetMapping("/{id}")
    public Conversation get(@AuthenticationPrincipal User user, @PathVariable UUID id) {
        return service.get(user, id);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal User user, @PathVariable UUID id) {
        service.delete(user, id);
        return ResponseEntity.noContent().build();
    }
}
