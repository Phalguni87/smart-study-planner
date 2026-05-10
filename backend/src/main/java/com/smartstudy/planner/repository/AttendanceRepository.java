package com.smartstudy.planner.repository;

import com.smartstudy.planner.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByUserIdOrderByIdAsc(Long userId);
    Optional<Attendance> findByIdAndUserId(Long id, Long userId);
}
