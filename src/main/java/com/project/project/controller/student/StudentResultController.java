package com.project.project.controller.student;

import com.project.project.io.AssignmentResultResponse;
import com.project.project.service.student.StudentResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/student/results")
@RequiredArgsConstructor
public class StudentResultController {

    private final StudentResultService resultService;

    @GetMapping("/{assignmentId}")
    public AssignmentResultResponse getResult(
            @PathVariable Long assignmentId,
            Principal principal
    ) {
        return resultService.getResult(
                assignmentId,
                principal.getName()
        );
    }
}
