package com.smartstudy.planner.controller;

import com.smartstudy.planner.dto.AuthDtos.UserResponse;
import com.smartstudy.planner.dto.PlannerDtos.*;
import com.smartstudy.planner.model.User;
import com.smartstudy.planner.service.AuthService;
import com.smartstudy.planner.service.PlannerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PlannerController {
    private final PlannerService plannerService;
    private final AuthService authService;

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return authService.toUserResponse(current(authentication));
    }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard(Authentication authentication) {
        return plannerService.dashboard(current(authentication));
    }

    @GetMapping("/subjects")
    public List<SubjectResponse> subjects(Authentication authentication) {
        return plannerService.subjects(current(authentication));
    }

    @PostMapping("/subjects")
    public SubjectResponse createSubject(Authentication authentication, @Valid @RequestBody SubjectRequest request) {
        return plannerService.createSubject(current(authentication), request);
    }

    @PutMapping("/subjects/{id}")
    public SubjectResponse updateSubject(Authentication authentication, @PathVariable Long id, @Valid @RequestBody SubjectRequest request) {
        return plannerService.updateSubject(current(authentication), id, request);
    }

    @DeleteMapping("/subjects/{id}")
    public void deleteSubject(Authentication authentication, @PathVariable Long id) {
        plannerService.deleteSubject(current(authentication), id);
    }

    @GetMapping("/timetable")
    public List<TimetableResponse> timetable(Authentication authentication) {
        return plannerService.timetable(current(authentication));
    }

    @PostMapping("/timetable")
    public TimetableResponse createTimetable(Authentication authentication, @Valid @RequestBody TimetableRequest request) {
        return plannerService.createTimetable(current(authentication), request);
    }

    @PutMapping("/timetable/{id}")
    public TimetableResponse updateTimetable(Authentication authentication, @PathVariable Long id, @Valid @RequestBody TimetableRequest request) {
        return plannerService.updateTimetable(current(authentication), id, request);
    }

    @DeleteMapping("/timetable/{id}")
    public void deleteTimetable(Authentication authentication, @PathVariable Long id) {
        plannerService.deleteTimetable(current(authentication), id);
    }

    @GetMapping("/assignments")
    public List<AssignmentResponse> assignments(Authentication authentication) {
        return plannerService.assignments(current(authentication));
    }

    @PostMapping("/assignments")
    public AssignmentResponse createAssignment(Authentication authentication, @Valid @RequestBody AssignmentRequest request) {
        return plannerService.createAssignment(current(authentication), request);
    }

    @PutMapping("/assignments/{id}")
    public AssignmentResponse updateAssignment(Authentication authentication, @PathVariable Long id, @Valid @RequestBody AssignmentRequest request) {
        return plannerService.updateAssignment(current(authentication), id, request);
    }

    @PatchMapping("/assignments/{id}/toggle")
    public AssignmentResponse toggleAssignment(Authentication authentication, @PathVariable Long id) {
        return plannerService.toggleAssignment(current(authentication), id);
    }

    @DeleteMapping("/assignments/{id}")
    public void deleteAssignment(Authentication authentication, @PathVariable Long id) {
        plannerService.deleteAssignment(current(authentication), id);
    }

    @GetMapping("/attendance")
    public List<AttendanceResponse> attendance(Authentication authentication) {
        return plannerService.attendance(current(authentication));
    }

    @PostMapping("/attendance")
    public AttendanceResponse createAttendance(Authentication authentication, @Valid @RequestBody AttendanceRequest request) {
        return plannerService.createAttendance(current(authentication), request);
    }

    @PutMapping("/attendance/{id}")
    public AttendanceResponse updateAttendance(Authentication authentication, @PathVariable Long id, @Valid @RequestBody AttendanceRequest request) {
        return plannerService.updateAttendance(current(authentication), id, request);
    }

    @DeleteMapping("/attendance/{id}")
    public void deleteAttendance(Authentication authentication, @PathVariable Long id) {
        plannerService.deleteAttendance(current(authentication), id);
    }

    @GetMapping("/goals")
    public List<StudyGoalResponse> goals(Authentication authentication) {
        return plannerService.goals(current(authentication));
    }

    @PostMapping("/goals")
    public StudyGoalResponse createGoal(Authentication authentication, @Valid @RequestBody StudyGoalRequest request) {
        return plannerService.createGoal(current(authentication), request);
    }

    @PutMapping("/goals/{id}")
    public StudyGoalResponse updateGoal(Authentication authentication, @PathVariable Long id, @Valid @RequestBody StudyGoalRequest request) {
        return plannerService.updateGoal(current(authentication), id, request);
    }

    @DeleteMapping("/goals/{id}")
    public void deleteGoal(Authentication authentication, @PathVariable Long id) {
        plannerService.deleteGoal(current(authentication), id);
    }

    private User current(Authentication authentication) {
        return authService.currentUser(authentication.getName());
    }
}
