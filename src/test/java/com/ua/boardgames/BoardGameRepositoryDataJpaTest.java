package com.ua.boardgames;

import com.ua.boardgames.domain.BoardGame;
import com.ua.boardgames.repository.BoardGameJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class BoardGameRepositoryDataJpaTest extends PostgresIntegrationBase {
    @Autowired BoardGameJpaRepository repository;
    @Autowired TestEntityManager entityManager;

    @BeforeEach
    void clear() {
        repository.deleteAllInBatch();
        entityManager.clear();
    }

    BoardGame save(String title, String category, String description, int price) {
        return repository.saveAndFlush(new BoardGame(null, title, category, 2, 4, 30, BigDecimal.valueOf(price), null, description));
    }

    @Test
    void pageReturnsRequestedSizeAndSort() {
        for (int i = 1; i <= 25; i++) save("Game " + i, "Strategy", "Description", i);
        var first = repository.findAll(PageRequest.of(0, 10, Sort.by("price").descending()));
        var second = repository.findAll(PageRequest.of(1, 10, Sort.by("price").descending()));
        assertThat(first.getContent()).hasSize(10);
        assertThat(first.getTotalElements()).isEqualTo(25);
        assertThat(first.getTotalPages()).isEqualTo(3);
        assertThat(first.getContent().getFirst().getPrice()).isEqualByComparingTo("25");
        assertThat(second.getContent().getFirst().getPrice()).isEqualByComparingTo("15");
    }

    @Test
    void searchFindsWordNotSubstring() {
        var match = save("Castle", "Strategy", "Trade", 100);
        save("Castles", "Family", "Adventure", 200);
        assertThat(repository.searchFullText("castle")).extracting(BoardGame::getId).containsExactly(match.getId());
        assertThat(repository.searchFullText("cast")).isEmpty();
    }

    @Test
    void multipleWordsNarrowResults() {
        var match = save("Castle", "Strategy", "Trade", 100);
        save("Castle", "Family", "Adventure", 200);
        assertThat(repository.searchFullText("castle trade")).extracting(BoardGame::getId).containsExactly(match.getId());
    }

    @Test
    void searchRanksRepeatedWordHigher() {
        save("Castle", "Family", "Adventure", 100);
        var best = save("Castle", "Strategy", "Castle castle castle", 200);
        assertThat(repository.searchFullText("castle").getFirst().getId()).isEqualTo(best.getId());
    }

    @Test
    void filterIgnoresCase() {
        var match = save("Castle", "Strategy", "Trade", 100);
        save("Cards", "Family", "Adventure", 200);
        assertThat(repository.findByCategoryIgnoreCase("strategy", PageRequest.of(0, 10)).getContent()).extracting(BoardGame::getId).containsExactly(match.getId());
    }

    @Test
    void triggerUpdatesSearchVector() {
        var old = save("Castle", "Strategy", "Trade", 100);
        repository.saveAndFlush(new BoardGame(old.getId(), "Ocean", "Strategy", 2, 4, 30, BigDecimal.valueOf(100), null, "Sailing"));
        entityManager.clear();
        assertThat(repository.searchFullText("castle")).isEmpty();
        assertThat(repository.searchFullText("ocean")).extracting(BoardGame::getId).containsExactly(old.getId());
    }
}
