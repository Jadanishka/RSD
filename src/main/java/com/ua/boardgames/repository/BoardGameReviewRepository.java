package com.ua.boardgames.repository;

import com.ua.boardgames.domain.BoardGameReview;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface BoardGameReviewRepository extends MongoRepository<BoardGameReview, String> {
    List<BoardGameReview> findByBoardGameIdOrderByCreatedAtDesc(Long boardGameId);
    List<BoardGameReview> findByBoardGameIdAndRepliesPlayerNameOrderByCreatedAtDesc(Long boardGameId, String playerName);
}
