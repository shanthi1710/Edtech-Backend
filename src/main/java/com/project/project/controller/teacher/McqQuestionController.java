package com.project.project.controller.teacher;

import com.project.project.io.CreateMcqQuestionRequest;
import com.project.project.io.McqQuestionResponse;

import com.project.project.io.UpdateMcqQuestionRequest;
import com.project.project.service.teacher.McqQuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/teacher/mcq")
@RequiredArgsConstructor
public class McqQuestionController {

    private final McqQuestionService mcqService;

    @PostMapping
    public String addMcq(
            @Valid @RequestBody CreateMcqQuestionRequest request,
            Principal principal
    ) {
        mcqService.addMcqQuestion(request, principal.getName());
        return "MCQ questions added successfully";
    }

    @GetMapping("/assignment/{assignmentId}")
    public List<McqQuestionResponse> getMcqs(
            @PathVariable Long assignmentId,
            Principal principal
    ) {
        return mcqService.getMcqsByAssignment(assignmentId, principal.getName());
    }

    @PutMapping("/{assignmentId}")
    public String updateMcq(
            @PathVariable Long assignmentId,
            @RequestBody List<UpdateMcqQuestionRequest> requests,
            Principal principal
    ) {
        mcqService.updateMcqs(assignmentId, requests, principal.getName());
        return "MCQs updated successfully";
    }


}
