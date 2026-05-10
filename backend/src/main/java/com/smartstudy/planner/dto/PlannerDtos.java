package com.smartstudy.planner.dto;

import com.smartstudy.planner.model.GoalType;
import com.smartstudy.planner.model.Priority;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class PlannerDtos {
    public record SubjectRequest(@NotBlank String name, @NotBlank String color) {}
    public record SubjectResponse(Long id, String name, String color) {}

    public record TimetableRequest(
            @NotNull DayOfWeek dayOfWeek,
            @NotNull LocalTime startTime,
            @NotNull LocalTime endTime,
            String room,
            @NotNull Long subjectId
    ) {}
    public record TimetableResponse(Long id, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, String room, SubjectResponse subject) {}

    public record AssignmentRequest(
            @NotBlank String title,
            String description,
            @NotNull LocalDate dueDate,
            @NotNull Priority priority,
            boolean completed,
            @NotNull Long subjectId
    ) {}
    public record AssignmentResponse(Long id, String title, String description, LocalDate dueDate, Priority priority, boolean completed, SubjectResponse subject) {}

    public record AttendanceRequest(@Min(0) int totalClasses, @Min(0) int attendedClasses, @NotNull Long subjectId) {}
    public record AttendanceResponse(Long id, int totalClasses, int attendedClasses, double percentage, boolean lowAttendance, SubjectResponse subject) {}

    public record StudyGoalRequest(
            @NotBlank String title,
            @NotNull GoalType type,
            @NotNull @DecimalMin("0.25") BigDecimal targetHours,
            @NotNull @DecimalMin("0.0") BigDecimal completedHours,
            @NotNull LocalDate targetDate,
            boolean completed
    ) {}
    public record StudyGoalResponse(Long id, String title, GoalType type, BigDecimal targetHours, BigDecimal completedHours, LocalDate targetDate, boolean completed, double progress) {}

    public record DashboardResponse(
            long pendingAssignments,
            long todayClasses,
            double averageAttendance,
            long activeGoals,
            List<AssignmentResponse> upcomingAssignments,
            List<AttendanceResponse> attendance,
            List<StudyGoalResponse> goals,
            LocalDate nextExamDate,
            long daysUntilExam
    ) {}
}
