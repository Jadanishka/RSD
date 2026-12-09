package com.ua.boardgames.repository;

import com.ua.boardgames.domain.BoardGame;
import org.springframework.stereotype.Repository;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryBoardGameRepository implements BoardGameRepository {
    private final ConcurrentHashMap<Long, BoardGame> games = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @Override
    public List<BoardGame> findAll() {
        return games.values().stream().sorted(Comparator.comparing(BoardGame::getId)).toList();
    }

    @Override
    public Optional<BoardGame> findById(Long id) {
        return Optional.ofNullable(games.get(id));
    }

    @Override
    public BoardGame save(BoardGame game) {
        if (game.getId() == null) {
            game.setId(nextId.getAndIncrement());
        }
        games.put(game.getId(), game);
        return game;
    }

    @Override
    public List<BoardGame> findByCategory(String category) {
        return findAll().stream().filter(game -> game.getCategory().equalsIgnoreCase(category)).toList();
    }

    @Override
    public boolean deleteById(Long id) {
        return games.remove(id) != null;
    }

    @Override
    public void deleteAll() {
        games.clear();
    }
}
