package com.project.project.controller.teacher;

import com.project.project.io.TeacherAssignmentSubmissionsResponse;
import com.project.project.service.teacher.TeacherSubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/teacher/assignments")
@RequiredArgsConstructor
public class TeacherSubmissionController {

    private final TeacherSubmissionService submissionService;

    @GetMapping("/{assignmentId}/submissions")
    public List<TeacherAssignmentSubmissionsResponse> getSubmissions(
            @PathVariable Long assignmentId,
            Principal principal
    ) {
        return submissionService.getAssignmentSubmissions(
                assignmentId,
                principal.getName()
        );
    }
}
