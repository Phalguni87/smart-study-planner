package com.smartstudy.planner.service;

import com.smartstudy.planner.dto.PlannerDtos.*;
import com.smartstudy.planner.exception.ResourceNotFoundException;
import com.smartstudy.planner.model.*;
import com.smartstudy.planner.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlannerService {
    private final SubjectRepository subjectRepository;
    private final TimetableRepository timetableRepository;
    private final AssignmentRepository assignmentRepository;
    private final AttendanceRepository attendanceRepository;
    private final StudyGoalRepository studyGoalRepository;

    public List<SubjectResponse> subjects(User user) {
        return subjectRepository.findByUserIdOrderByNameAsc(user.getId()).stream().map(this::subjectResponse).toList();
    }

    public SubjectResponse createSubject(User user, SubjectRequest request) {
        return subjectResponse(subjectRepository.save(Subject.builder().name(request.name()).color(request.color()).user(user).build()));
    }

    public SubjectResponse updateSubject(User user, Long id, SubjectRequest request) {
        Subject subject = ownedSubject(user, id);
        subject.setName(request.name());
        subject.setColor(request.color());
        return subjectResponse(subjectRepository.save(subject));
    }

    public void deleteSubject(User user, Long id) {
        subjectRepository.delete(ownedSubject(user, id));
    }

    public List<TimetableResponse> timetable(User user) {
        return timetableRepository.findByUserIdOrderByDayOfWeekAscStartTimeAsc(user.getId()).stream().map(this::timetableResponse).toList();
    }

    public TimetableResponse createTimetable(User user, TimetableRequest request) {
        validateTimes(request.startTime(), request.endTime());
        TimetableEntry entry = TimetableEntry.builder()
                .dayOfWeek(request.dayOfWeek()).startTime(request.startTime()).endTime(request.endTime())
                .room(request.room()).subject(ownedSubject(user, request.subjectId())).user(user).build();
        return timetableResponse(timetableRepository.save(entry));
    }

    public TimetableResponse updateTimetable(User user, Long id, TimetableRequest request) {
        validateTimes(request.startTime(), request.endTime());
        TimetableEntry entry = timetableRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Timetable entry not found"));
        entry.setDayOfWeek(request.dayOfWeek());
        entry.setStartTime(request.startTime());
        entry.setEndTime(request.endTime());
        entry.setRoom(request.room());
        entry.setSubject(ownedSubject(user, request.subjectId()));
        return timetableResponse(timetableRepository.save(entry));
    }

    public void deleteTimetable(User user, Long id) {
        timetableRepository.delete(timetableRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Timetable entry not found")));
    }

    public List<AssignmentResponse> assignments(User user) {
        return assignmentRepository.findByUserIdOrderByDueDateAsc(user.getId()).stream().map(this::assignmentResponse).toList();
    }

    public AssignmentResponse createAssignment(User user, AssignmentRequest request) {
        Assignment assignment = Assignment.builder()
                .title(request.title()).description(request.description()).dueDate(request.dueDate())
                .priority(request.priority()).completed(request.completed())
                .subject(ownedSubject(user, request.subjectId())).user(user).build();
        return assignmentResponse(assignmentRepository.save(assignment));
    }

    public AssignmentResponse updateAssignment(User user, Long id, AssignmentRequest request) {
        Assignment assignment = ownedAssignment(user, id);
        assignment.setTitle(request.title());
        assignment.setDescription(request.description());
        assignment.setDueDate(request.dueDate());
        assignment.setPriority(request.priority());
        assignment.setCompleted(request.completed());
        assignment.setSubject(ownedSubject(user, request.subjectId()));
        return assignmentResponse(assignmentRepository.save(assignment));
    }

    public AssignmentResponse toggleAssignment(User user, Long id) {
        Assignment assignment = ownedAssignment(user, id);
        assignment.setCompleted(!assignment.isCompleted());
        return assignmentResponse(assignmentRepository.save(assignment));
    }

    public void deleteAssignment(User user, Long id) {
        assignmentRepository.delete(ownedAssignment(user, id));
    }

    public List<AttendanceResponse> attendance(User user) {
        return attendanceRepository.findByUserIdOrderByIdAsc(user.getId()).stream().map(this::attendanceResponse).toList();
    }

    public AttendanceResponse createAttendance(User user, AttendanceRequest request) {
        validateAttendance(request);
        Attendance attendance = Attendance.builder()
                .totalClasses(request.totalClasses()).attendedClasses(request.attendedClasses())
                .subject(ownedSubject(user, request.subjectId())).user(user).build();
        return attendanceResponse(attendanceRepository.save(attendance));
    }

    public AttendanceResponse updateAttendance(User user, Long id, AttendanceRequest request) {
        validateAttendance(request);
        Attendance attendance = attendanceRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found"));
        attendance.setTotalClasses(request.totalClasses());
        attendance.setAttendedClasses(request.attendedClasses());
        attendance.setSubject(ownedSubject(user, request.subjectId()));
        return attendanceResponse(attendanceRepository.save(attendance));
    }

    public void deleteAttendance(User user, Long id) {
        attendanceRepository.delete(attendanceRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found")));
    }

    public List<StudyGoalResponse> goals(User user) {
        return studyGoalRepository.findByUserIdOrderByTargetDateAsc(user.getId()).stream().map(this::goalResponse).toList();
    }

    public StudyGoalResponse createGoal(User user, StudyGoalRequest request) {
        StudyGoal goal = StudyGoal.builder()
                .title(request.title()).type(request.type()).targetHours(request.targetHours())
                .completedHours(request.completedHours()).targetDate(request.targetDate())
                .completed(request.completed()).user(user).build();
        return goalResponse(studyGoalRepository.save(goal));
    }

    public StudyGoalResponse updateGoal(User user, Long id, StudyGoalRequest request) {
        StudyGoal goal = studyGoalRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Study goal not found"));
        goal.setTitle(request.title());
        goal.setType(request.type());
        goal.setTargetHours(request.targetHours());
        goal.setCompletedHours(request.completedHours());
        goal.setTargetDate(request.targetDate());
        goal.setCompleted(request.completed());
        return goalResponse(studyGoalRepository.save(goal));
    }

    public void deleteGoal(User user, Long id) {
        studyGoalRepository.delete(studyGoalRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Study goal not found")));
    }

    public DashboardResponse dashboard(User user) {
        List<AttendanceResponse> attendance = attendance(user);
        double avgAttendance = attendance.stream().mapToDouble(AttendanceResponse::percentage).average().orElse(0);
        LocalDate today = LocalDate.now();
        long todayClasses = timetableRepository.findByUserIdOrderByDayOfWeekAscStartTimeAsc(user.getId()).stream()
                .filter(entry -> entry.getDayOfWeek() == DayOfWeek.from(today)).count();
        List<StudyGoalResponse> activeGoals = studyGoalRepository.findByUserIdAndTargetDateGreaterThanEqualOrderByTargetDateAsc(user.getId(), today)
                .stream().filter(goal -> !goal.isCompleted()).map(this::goalResponse).limit(4).toList();
        LocalDate nextExam = today.plusDays(21);
        return new DashboardResponse(
                assignmentRepository.countByUserIdAndCompletedFalse(user.getId()),
                todayClasses,
                round(avgAttendance),
                activeGoals.size(),
                assignmentRepository.findTop5ByUserIdAndCompletedFalseAndDueDateGreaterThanEqualOrderByDueDateAsc(user.getId(), today).stream().map(this::assignmentResponse).toList(),
                attendance,
                activeGoals,
                nextExam,
                ChronoUnit.DAYS.between(today, nextExam)
        );
    }

    private Subject ownedSubject(User user, Long id) {
        return subjectRepository.findByIdAndUserId(id, user.getId()).orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
    }

    private Assignment ownedAssignment(User user, Long id) {
        return assignmentRepository.findByIdAndUserId(id, user.getId()).orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
    }

    private void validateTimes(java.time.LocalTime start, java.time.LocalTime end) {
        if (!end.isAfter(start)) throw new IllegalArgumentException("End time must be after start time");
    }

    private void validateAttendance(AttendanceRequest request) {
        if (request.attendedClasses() > request.totalClasses()) throw new IllegalArgumentException("Attended classes cannot exceed total classes");
    }

    private SubjectResponse subjectResponse(Subject subject) {
        return new SubjectResponse(subject.getId(), subject.getName(), subject.getColor());
    }

    private TimetableResponse timetableResponse(TimetableEntry entry) {
        return new TimetableResponse(entry.getId(), entry.getDayOfWeek(), entry.getStartTime(), entry.getEndTime(), entry.getRoom(), subjectResponse(entry.getSubject()));
    }

    private AssignmentResponse assignmentResponse(Assignment assignment) {
        return new AssignmentResponse(assignment.getId(), assignment.getTitle(), assignment.getDescription(), assignment.getDueDate(), assignment.getPriority(), assignment.isCompleted(), subjectResponse(assignment.getSubject()));
    }

    private AttendanceResponse attendanceResponse(Attendance attendance) {
        double percentage = attendance.getTotalClasses() == 0 ? 0 : (attendance.getAttendedClasses() * 100.0 / attendance.getTotalClasses());
        return new AttendanceResponse(attendance.getId(), attendance.getTotalClasses(), attendance.getAttendedClasses(), round(percentage), percentage < 75, subjectResponse(attendance.getSubject()));
    }

    private StudyGoalResponse goalResponse(StudyGoal goal) {
        BigDecimal target = goal.getTargetHours();
        double progress = target.compareTo(BigDecimal.ZERO) == 0 ? 0 : goal.getCompletedHours().divide(target, 4, RoundingMode.HALF_UP).doubleValue() * 100;
        return new StudyGoalResponse(goal.getId(), goal.getTitle(), goal.getType(), goal.getTargetHours(), goal.getCompletedHours(), goal.getTargetDate(), goal.isCompleted(), Math.min(100, round(progress)));
    }

    private double round(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
