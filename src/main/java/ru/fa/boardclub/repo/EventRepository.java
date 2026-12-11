package ru.fa.boardclub.repo;

import ru.fa.boardclub.domain.GameEvent;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;

public interface EventRepository extends JpaRepository<GameEvent, Long> {
    @EntityGraph(attributePaths = {"game", "game.category"})
    List<GameEvent> findAllByOrderByStartsAtAsc();
    @Override
    @EntityGraph(attributePaths = {"game", "game.category"})
    Optional<GameEvent> findById(Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from GameEvent e where e.id=:id")
    Optional<GameEvent> lockById(@Param("id") Long id);
    boolean existsByGameId(Long id);
}
