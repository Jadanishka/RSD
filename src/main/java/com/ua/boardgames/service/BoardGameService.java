package com.ua.boardgames.service;

import com.ua.boardgames.web.dto.BoardGameCardDto;
import com.ua.boardgames.web.dto.BoardGameDetailDto;
import com.ua.boardgames.web.dto.BoardGameRequest;
import java.util.List;
import org.springframework.data.domain.Pageable;
import com.ua.boardgames.web.dto.PageDto;

public interface BoardGameService {
    List<BoardGameCardDto> findAll(String category);
    BoardGameDetailDto create(BoardGameRequest request);
    BoardGameDetailDto update(Long id, BoardGameRequest request);
    void delete(Long id);
    PageDto<BoardGameCardDto> page(String category, Pageable pageable);
    List<BoardGameCardDto> affordable();
    long countByCategory(String category);
    BoardGameDetailDto findById(Long id);
    List<BoardGameCardDto> search(String q);
}
