package com.smartstudy.planner.repository;

import com.smartstudy.planner.model.TimetableEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TimetableRepository extends JpaRepository<TimetableEntry, Long> {
    List<TimetableEntry> findByUserIdOrderByDayOfWeekAscStartTimeAsc(Long userId);
    Optional<TimetableEntry> findByIdAndUserId(Long id, Long userId);
}
