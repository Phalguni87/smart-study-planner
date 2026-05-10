package com.smartstudy.planner.config;

import com.smartstudy.planner.model.*;
import com.smartstudy.planner.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DemoDataSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final TimetableRepository timetableRepository;
    private final AssignmentRepository assignmentRepository;
    private final AttendanceRepository attendanceRepository;
    private final StudyGoalRepository studyGoalRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail("demo@smartstudy.dev")) {
            return;
        }

        User user = userRepository.save(User.builder()
                .name("Demo Student")
                .email("demo@smartstudy.dev")
                .password(passwordEncoder.encode("password"))
                .build());

        Subject dataStructures = saveSubject("Data Structures", "#2563eb", user);
        Subject operatingSystems = saveSubject("Operating Systems", "#16a34a", user);
        Subject databases = saveSubject("Database Systems", "#f97316", user);
        Subject discreteMath = saveSubject("Discrete Math", "#9333ea", user);

        timetableRepository.saveAll(List.of(
                TimetableEntry.builder().dayOfWeek(DayOfWeek.MONDAY).startTime(LocalTime.of(9, 0)).endTime(LocalTime.of(10, 0)).room("A-201").subject(dataStructures).user(user).build(),
                TimetableEntry.builder().dayOfWeek(DayOfWeek.TUESDAY).startTime(LocalTime.of(11, 0)).endTime(LocalTime.of(12, 0)).room("Lab-3").subject(databases).user(user).build(),
                TimetableEntry.builder().dayOfWeek(DayOfWeek.WEDNESDAY).startTime(LocalTime.of(10, 0)).endTime(LocalTime.of(11, 0)).room("B-102").subject(operatingSystems).user(user).build(),
                TimetableEntry.builder().dayOfWeek(DayOfWeek.FRIDAY).startTime(LocalTime.of(14, 0)).endTime(LocalTime.of(15, 0)).room("A-201").subject(discreteMath).user(user).build()
        ));

        assignmentRepository.saveAll(List.of(
                Assignment.builder().title("AVL tree worksheet").description("Practice rotations and complexity questions.").dueDate(LocalDate.now().plusDays(2)).priority(Priority.HIGH).completed(false).subject(dataStructures).user(user).build(),
                Assignment.builder().title("SQL normalization notes").description("Prepare 2NF and 3NF examples.").dueDate(LocalDate.now().plusDays(5)).priority(Priority.MEDIUM).completed(false).subject(databases).user(user).build(),
                Assignment.builder().title("Deadlock case study").description("Summarize prevention strategies.").dueDate(LocalDate.now().minusDays(1)).priority(Priority.LOW).completed(true).subject(operatingSystems).user(user).build()
        ));

        attendanceRepository.saveAll(List.of(
                Attendance.builder().totalClasses(24).attendedClasses(20).subject(dataStructures).user(user).build(),
                Attendance.builder().totalClasses(22).attendedClasses(15).subject(operatingSystems).user(user).build(),
                Attendance.builder().totalClasses(18).attendedClasses(16).subject(databases).user(user).build(),
                Attendance.builder().totalClasses(20).attendedClasses(18).subject(discreteMath).user(user).build()
        ));

        studyGoalRepository.saveAll(List.of(
                StudyGoal.builder().title("Revise graph algorithms").type(GoalType.DAILY).targetHours(BigDecimal.valueOf(2.5)).completedHours(BigDecimal.valueOf(1.25)).targetDate(LocalDate.now()).completed(false).user(user).build(),
                StudyGoal.builder().title("Finish OS module 4").type(GoalType.WEEKLY).targetHours(BigDecimal.valueOf(8)).completedHours(BigDecimal.valueOf(3)).targetDate(LocalDate.now().plusDays(4)).completed(false).user(user).build(),
                StudyGoal.builder().title("Mock database exam").type(GoalType.DAILY).targetHours(BigDecimal.valueOf(2)).completedHours(BigDecimal.valueOf(2)).targetDate(LocalDate.now().minusDays(1)).completed(true).user(user).build()
        ));
    }

    private Subject saveSubject(String name, String color, User user) {
        return subjectRepository.save(Subject.builder().name(name).color(color).user(user).build());
    }
}
