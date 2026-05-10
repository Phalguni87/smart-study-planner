package com.smartstudy.planner.repository;

import com.smartstudy.planner.model.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findByUserIdOrderByNameAsc(Long userId);
    Optional<Subject> findByIdAndUserId(Long id, Long userId);
}
