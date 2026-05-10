package com.smartstudy.planner.repository;

import com.smartstudy.planner.model.StudyGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StudyGoalRepository extends JpaRepository<StudyGoal, Long> {
    List<StudyGoal> findByUserIdOrderByTargetDateAsc(Long userId);
    List<StudyGoal> findByUserIdAndTargetDateGreaterThanEqualOrderByTargetDateAsc(Long userId, LocalDate date);
    Optional<StudyGoal> findByIdAndUserId(Long id, Long userId);
}
