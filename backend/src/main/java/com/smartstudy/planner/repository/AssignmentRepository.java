package com.smartstudy.planner.repository;

import com.smartstudy.planner.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByUserIdOrderByDueDateAsc(Long userId);
    List<Assignment> findTop5ByUserIdAndCompletedFalseAndDueDateGreaterThanEqualOrderByDueDateAsc(Long userId, LocalDate date);
    long countByUserIdAndCompletedFalse(Long userId);
    Optional<Assignment> findByIdAndUserId(Long id, Long userId);
}
