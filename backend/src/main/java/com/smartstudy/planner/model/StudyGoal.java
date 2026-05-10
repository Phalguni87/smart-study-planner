package com.smartstudy.planner.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "study_goals")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudyGoal {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String title;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private GoalType type;
    @Column(name = "target_hours", nullable = false)
    private BigDecimal targetHours;
    @Column(name = "completed_hours", nullable = false)
    private BigDecimal completedHours;
    @Column(name = "target_date", nullable = false)
    private LocalDate targetDate;
    @Column(nullable = false)
    private boolean completed;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
