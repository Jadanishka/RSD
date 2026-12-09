package com.ua.boardgames.web;

import com.ua.boardgames.service.BoardGameReviewService;
import com.ua.boardgames.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/boardgames/{gameId}/reviews")
public class BoardGameReviewController {
    private final BoardGameReviewService service;

    public BoardGameReviewController(BoardGameReviewService service) {
        this.service = service;
    }

    @GetMapping
    public List<ReviewDto> list(@PathVariable Long gameId, @RequestParam(required = false) String replyAuthor) {
        return service.list(gameId, replyAuthor);
    }

    @GetMapping("/{id}")
    public ReviewDto get(@PathVariable Long gameId, @PathVariable String id) {
        return service.get(gameId, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto create(@PathVariable Long gameId, @Valid @RequestBody ReviewRequest req) {
        return service.create(gameId, req);
    }

    @PutMapping("/{id}")
    public ReviewDto update(@PathVariable Long gameId, @PathVariable String id, @Valid @RequestBody ReviewRequest req) {
        return service.update(gameId, id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long gameId, @PathVariable String id) {
        service.delete(gameId, id);
    }

    @PostMapping("/{id}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDto reply(@PathVariable Long gameId, @PathVariable String id, @Valid @RequestBody ReplyRequest req) {
        return service.reply(gameId, id, req);
    }
}
