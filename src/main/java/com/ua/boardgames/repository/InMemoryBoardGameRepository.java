package com.ua.boardgames.repository;

import com.ua.boardgames.domain.BoardGame;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.Comparator;
import java.math.BigDecimal;
import org.springframework.data.domain.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
@org.springframework.context.annotation.Profile("inmemory")
public class InMemoryBoardGameRepository implements BoardGameRepository {
    private final Map<Long, BoardGame> games = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public synchronized List<BoardGame> findAll() {
        return new ArrayList<>(games.values());
    }

    @Override
    public synchronized Optional<BoardGame> findById(Long id) {
        return Optional.ofNullable(games.get(id));
    }

    @Override
    public synchronized BoardGame save(BoardGame game) {
        if (game.getId() == null) {
            game.setId(nextId);
            nextId++;
        }
        games.put(game.getId(), game);
        return game;
    }
    @Override
    public synchronized List<BoardGame> findByCategory(String category) {
        List<BoardGame> result = new ArrayList<>();
        for (BoardGame game : games.values()) {
            if (game.getCategory().equalsIgnoreCase(category)) {
                result.add(game);
            }
        }
        return result;
    }

    @Override
    public synchronized void deleteById(Long id) {
        games.remove(id);
    }

    @Override
    public synchronized void deleteAll() {
        games.clear();
    }
    public synchronized Page<BoardGame> findPage(String category, Pageable pageable) {
        List<BoardGame> list = category == null || category.isBlank() ? findAll() : findByCategory(category);
        Comparator<BoardGame> comparator = (a, b) -> 0;
        for (Sort.Order order : pageable.getSort()) {
            Comparator<BoardGame> next = switch (order.getProperty()) {
                case "id" -> Comparator.comparing(BoardGame::getId);
                case "title" -> Comparator.comparing(BoardGame::getTitle);
                case "category" -> Comparator.comparing(BoardGame::getCategory);
                case "price" -> Comparator.comparing(BoardGame::getPrice);
                case "minPlayers" -> Comparator.comparing(BoardGame::getMinPlayers);
                case "maxPlayers" -> Comparator.comparing(BoardGame::getMaxPlayers);
                case "durationMinutes" -> Comparator.comparing(BoardGame::getDurationMinutes);
                case "coverUrl" -> Comparator.comparing(BoardGame::getCoverUrl, Comparator.nullsLast(Comparator.naturalOrder()));
                case "description" -> Comparator.comparing(BoardGame::getDescription, Comparator.nullsLast(Comparator.naturalOrder()));
                default -> throw new IllegalArgumentException("Unknown sort field");
            };
            comparator = comparator.thenComparing(order.isAscending() ? next : next.reversed());
        }
        list.sort(comparator);
        int start = (int) Math.min(pageable.getOffset(), list.size());
        int end = (int) Math.min((long) start + pageable.getPageSize(), list.size());
        return new PageImpl<>(list.subList(start, end), pageable, list.size());
    }
    public synchronized List<BoardGame> findAffordable() {
        return findAll().stream().filter(g -> g.getPrice().compareTo(new BigDecimal("1000")) <= 0).toList();
    }
    public synchronized long countByCategory(String category) { return findByCategory(category).size(); }
    public synchronized List<BoardGame> searchFullText(String q) {
        List<String> terms = words(q);
        if (terms.isEmpty()) return List.of();
        return games.values().stream().filter(g -> words(g.getTitle() + " " + g.getDescription()).containsAll(terms))
                .sorted(Comparator.<BoardGame>comparingLong(g -> words(g.getTitle() + " " + g.getDescription()).stream().filter(terms::contains).count()).reversed().thenComparing(BoardGame::getId)).toList();
    }
    private List<String> words(String text) {
        return java.util.Arrays.stream(text.toLowerCase(java.util.Locale.ROOT).split("[^\\p{L}\\p{N}]+")).filter(s -> !s.isBlank()).toList();
    }
}
