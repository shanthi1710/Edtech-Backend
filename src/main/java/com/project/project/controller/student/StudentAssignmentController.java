package com.project.project.controller.student;

import com.project.project.io.*;
import com.project.project.service.student.StudentAssignmentService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/student/assignments")
@RequiredArgsConstructor
public class StudentAssignmentController {

    private final StudentAssignmentService assignmentService;

    // SUBMIT TEXT ASSIGNMENT
    @PostMapping("/submit-text")
    public String submitText(
            @RequestBody SubmitTextAssignmentRequest request,
            Principal principal
    ) {
        assignmentService.submitTextAssignment(request, principal.getName());
        return "Text assignment submitted successfully";
    }

    // SUBMIT MCQ ASSIGNMENT
    @PostMapping("/submit-mcq")
    public String submitMcq(
            @RequestBody SubmitMcqAssignmentRequest request,
            Principal principal
    ) {
        assignmentService.submitMcqAssignment(request, principal.getName());
        return "MCQ assignment submitted successfully";
    }

    @GetMapping("/{assignmentId}")
    public StudentAssignmentViewResponse viewAssignment(
            @PathVariable Long assignmentId,
            Principal principal
    ) {
        return assignmentService.viewAssignmentWithQuestions(
                assignmentId,
                principal.getName()
        );
    }

    @GetMapping("/submitted")
    public List<StudentSubmittedAssignmentResponse> mySubmissions(Principal principal) {
        return assignmentService.getMySubmittedAssignments(principal.getName());
    }

}
