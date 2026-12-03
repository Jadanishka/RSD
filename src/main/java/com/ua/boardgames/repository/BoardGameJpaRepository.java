package com.ua.boardgames.repository;
import com.ua.boardgames.domain.BoardGame;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
public interface BoardGameJpaRepository extends JpaRepository<BoardGame, Long> {
    List<BoardGame> findByCategoryIgnoreCase(String category);
    Page<BoardGame> findByCategoryIgnoreCase(String category, Pageable pageable);
    @Query(value = "SELECT * FROM affordable_board_games ORDER BY id", nativeQuery = true)
    List<BoardGame> findAffordable();
    @Query(value = "SELECT count_board_games_by_category(:category)", nativeQuery = true)
    long countCategory(@Param("category") String category);
}
