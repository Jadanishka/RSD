package com.ua.boardgames.repository;

import com.ua.boardgames.domain.BoardGame;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

public interface BoardGameRepository {
    List<BoardGame> findAll();
    Optional<BoardGame> findById(Long id);
    BoardGame save(BoardGame game);
    List<BoardGame> findByCategory(String category);
    void deleteById(Long id);
    void deleteAll();
    Page<BoardGame> findPage(String category, Pageable pageable);
    List<BoardGame> findAffordable();
    long countByCategory(String category);
    List<BoardGame> searchFullText(String q);
}
