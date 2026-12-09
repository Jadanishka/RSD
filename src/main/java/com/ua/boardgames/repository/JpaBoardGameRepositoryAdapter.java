package com.ua.boardgames.repository;
import com.ua.boardgames.domain.BoardGame;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
@Primary
@Profile("!inmemory")
public class JpaBoardGameRepositoryAdapter implements BoardGameRepository {
    private final BoardGameJpaRepository jpa;
    public JpaBoardGameRepositoryAdapter(BoardGameJpaRepository jpa) { this.jpa = jpa; }
    public List<BoardGame> findAll() { return jpa.findAll(); }
    public Optional<BoardGame> findById(Long id) { return jpa.findById(id); }
    public BoardGame save(BoardGame game) { return jpa.save(game); }
    public List<BoardGame> findByCategory(String category) { return jpa.findByCategoryIgnoreCase(category); }
    public void deleteById(Long id) { jpa.deleteById(id); }
    public void deleteAll() { jpa.deleteAll(); }
    public Page<BoardGame> findPage(String category, Pageable pageable) {
        return category == null || category.isBlank() ? jpa.findAll(pageable) : jpa.findByCategoryIgnoreCase(category, pageable);
    }
    public List<BoardGame> findAffordable() { return jpa.findAffordable(); }
    public long countByCategory(String category) { return jpa.countCategory(category); }
    public List<BoardGame> searchFullText(String q) { return jpa.searchFullText(q); }
}
