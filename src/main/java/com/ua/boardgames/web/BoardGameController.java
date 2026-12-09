package com.ua.boardgames.web;

import com.ua.boardgames.service.BoardGameService;
import com.ua.boardgames.web.dto.BoardGameCardDto;
import com.ua.boardgames.web.dto.BoardGameDetailDto;
import com.ua.boardgames.web.dto.BoardGameRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import com.ua.boardgames.web.dto.PageDto;

@RestController
@RequestMapping("/api/boardgames")
public class BoardGameController {
    private final BoardGameService service;

    public BoardGameController(BoardGameService service) {
        this.service = service;
    }

    @GetMapping
    public List<BoardGameCardDto> list(@RequestParam(required = false) String category) {
        return service.findAll(category);
    }

    @GetMapping("/page")
    public PageDto<BoardGameCardDto> page(@RequestParam(required = false) String category,
                                          @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return service.page(category, pageable);
    }
    @GetMapping("/affordable")
    public List<BoardGameCardDto> affordable() { return service.affordable(); }
    @GetMapping("/count")
    public Map<String, Long> count(@RequestParam String category) {
        return Map.of("count", service.countByCategory(category));
    }
    @GetMapping("/search")
    public List<BoardGameCardDto> search(@RequestParam String q) {
        return service.search(q);
    }
    @GetMapping("/{id}")
    public BoardGameDetailDto getOne(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BoardGameDetailDto create(@Valid @RequestBody BoardGameRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public BoardGameDetailDto update(@PathVariable Long id, @Valid @RequestBody BoardGameRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
