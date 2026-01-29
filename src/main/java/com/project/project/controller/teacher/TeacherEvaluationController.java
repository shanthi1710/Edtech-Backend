package com.project.project.controller.teacher;

import com.project.project.io.EvaluateTextAnswersBulkRequest;
import com.project.project.io.TextSubmissionResponse;
import com.project.project.service.teacher.TeacherEvaluationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
@RestController
@RequestMapping("/api/teacher/evaluation")
@RequiredArgsConstructor
public class TeacherEvaluationController {

    private final TeacherEvaluationService evaluationService;

    @GetMapping("/text/assignment/{assignmentId}/student/{studentId}")
    public List<TextSubmissionResponse> getStudentTextSubmissions(
            @PathVariable Long assignmentId,
            @PathVariable Long studentId,
            Principal principal
    ) {
        return evaluationService.getTextSubmissionsByStudent(
                assignmentId,
                studentId,
                principal.getName()
        );
    }

    @PostMapping("/text/student")
    public String evaluateStudentText(
            @RequestBody EvaluateTextAnswersBulkRequest request,
            Principal principal
    ) {
        evaluationService.evaluateTextAnswersBulk(request, principal.getName());
        return "Student text answers evaluated successfully";
    }

}
