package com.ua.boardgames.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;
import java.util.List;

@Document("board_game_reviews")
public record BoardGameReview(@Id String id, Long boardGameId, String playerName, int rating,
                              String text, Instant createdAt, List<Reply> replies) {
    public record Reply(String playerName, String text, Instant createdAt) {}
}
