package com.ua.boardgames.web.dto;

import java.time.Instant;
import java.util.List;

public record ReviewDto(String id, Long boardGameId, String playerName, int rating, String text,
                        Instant createdAt, List<ReplyDto> replies) {
    public record ReplyDto(String playerName, String text, Instant createdAt) {}
}
