package com.ua.boardgames.service;

import com.ua.boardgames.domain.BoardGameReview;
import com.ua.boardgames.exception.*;
import com.ua.boardgames.repository.*;
import com.ua.boardgames.web.dto.*;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class BoardGameReviewService {
    private final BoardGameRepository games;
    private final BoardGameReviewRepository reviews;

    public BoardGameReviewService(BoardGameRepository games, BoardGameReviewRepository reviews) {
        this.games = games;
        this.reviews = reviews;
    }

    private void requireGame(Long id) {
        games.findById(id).orElseThrow(() -> new BoardGameNotFoundException(id));
    }

    private BoardGameReview requireReview(Long gameId, String id) {
        requireGame(gameId);
        return reviews.findById(id).filter(r -> r.boardGameId().equals(gameId))
                .orElseThrow(() -> new ReviewNotFoundException(id));
    }

    private ReviewDto dto(BoardGameReview r) {
        return new ReviewDto(r.id(), r.boardGameId(), r.playerName(), r.rating(), r.text(), r.createdAt(),
                r.replies().stream().map(x -> new ReviewDto.ReplyDto(x.playerName(), x.text(), x.createdAt())).toList());
    }

    public List<ReviewDto> list(Long gameId, String replyAuthor) {
        requireGame(gameId);
        var result = replyAuthor == null ? reviews.findByBoardGameIdOrderByCreatedAtDesc(gameId)
                : reviews.findByBoardGameIdAndRepliesPlayerNameOrderByCreatedAtDesc(gameId, replyAuthor);
        return result.stream().map(this::dto).toList();
    }

    public ReviewDto get(Long gameId, String id) {
        return dto(requireReview(gameId, id));
    }

    public ReviewDto create(Long gameId, ReviewRequest req) {
        requireGame(gameId);
        return dto(reviews.save(new BoardGameReview(null, gameId, req.playerName(), req.rating(), req.text(), Instant.now(), List.of())));
    }

    public ReviewDto update(Long gameId, String id, ReviewRequest req) {
        var old = requireReview(gameId, id);
        return dto(reviews.save(new BoardGameReview(id, gameId, req.playerName(), req.rating(), req.text(), old.createdAt(), old.replies())));
    }

    public void delete(Long gameId, String id) {
        reviews.delete(requireReview(gameId, id));
    }

    public ReviewDto reply(Long gameId, String id, ReplyRequest req) {
        var old = requireReview(gameId, id);
        var replies = new ArrayList<>(old.replies());
        replies.add(new BoardGameReview.Reply(req.playerName(), req.text(), Instant.now()));
        return dto(reviews.save(new BoardGameReview(id, gameId, old.playerName(), old.rating(), old.text(), old.createdAt(), replies)));
    }
}
