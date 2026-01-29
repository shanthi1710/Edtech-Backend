package com.project.project.controller.teacher;

import com.project.project.io.AssignmentResponse;
import com.project.project.io.CreateAssignmentRequest;

import com.project.project.io.StudentResponse;
import com.project.project.io.UpdateAssignmentRequest;
import com.project.project.service.teacher.AssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/teacher/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    // CREATE ASSIGNMENT
    @PostMapping
    public String createAssignment(
            @Valid @RequestBody CreateAssignmentRequest request,
            Principal principal
    ) {
        assignmentService.createAssignment(request, principal.getName());
        return "Assignment created successfully";
    }

    // VIEW CLASS ASSIGNMENTS
    @GetMapping("/class/{classId}")
    public List<AssignmentResponse> getAssignments(
            @PathVariable Long classId,
            Principal principal
    ) {
        return assignmentService.getAssignmentsByClass(
                classId,
                principal.getName()
        );
    }

    @DeleteMapping("/{assignmentId}")
    public String removeAssignment(
            @PathVariable Long assignmentId,
            Principal principal
    ) {
        assignmentService.removeAssignment(assignmentId, principal.getName());
        return "Assignment removed successfully";
    }

    @PutMapping("/{assignmentId}/restore")
    public String restoreAssignment(
            @PathVariable Long assignmentId,
            Principal principal
    ) {
        assignmentService.restoreAssignment(assignmentId, principal.getName());
        return "Assignment restored successfully";
    }

    @GetMapping("/{assignmentId}/not-submitted")
    public List<StudentResponse> notSubmitted(
            @PathVariable Long assignmentId,
            Principal principal
    ) {
        return assignmentService.getNotSubmittedStudents(
                assignmentId,
                principal.getName()
        );
    }

    @PutMapping("/{assignmentId}")
    public String updateAssignment(
            @PathVariable Long assignmentId,
            @RequestBody UpdateAssignmentRequest request,
            Principal principal
    ) {
        assignmentService.updateAssignment(
                assignmentId,
                request,
                principal.getName()
        );
        return "Assignment updated successfully";
    }

}
