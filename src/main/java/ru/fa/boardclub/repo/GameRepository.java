package ru.fa.boardclub.repo;

import ru.fa.boardclub.domain.BoardGame;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface GameRepository extends JpaRepository<BoardGame, Long> {
    @EntityGraph(attributePaths = "category")
    List<BoardGame> findAllByOrderByTitleAsc();
    @Override
    @EntityGraph(attributePaths = "category")
    Optional<BoardGame> findById(Long id);
    boolean existsByCategoryId(Long id);
}
