package ru.fa.boardclub.repo;

import ru.fa.boardclub.domain.Booking;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    long countByEventId(Long id);
    boolean existsByUserId(Long id);
    boolean existsByUserIdAndEventId(Long userId, Long eventId);
    Optional<Booking> findByUserIdAndEventId(Long userId, Long eventId);
    Optional<Booking> findByIdAndEventId(Long id, Long eventId);
    @EntityGraph(attributePaths = {"event", "event.game"})
    List<Booking> findByUserIdOrderByEventStartsAtAsc(Long id);
    @EntityGraph(attributePaths = "user")
    List<Booking> findByEventIdOrderByCreatedAtAsc(Long id);
    @EntityGraph(attributePaths = "event")
    List<Booking> findAll();
    @Query("select b.event.id, count(b) from Booking b group by b.event.id")
    List<Object[]> countsByEvent();
    @Modifying
    @Query("delete from Booking b where b.event.id=:id")
    void deleteForEvent(@Param("id") Long id);
}
