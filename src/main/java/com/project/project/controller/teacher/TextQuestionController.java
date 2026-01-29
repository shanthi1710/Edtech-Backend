package com.project.project.controller.teacher;

import com.project.project.io.CreateTextQuestionRequest;
import com.project.project.io.TextQuestionResponse;

import com.project.project.io.UpdateTextQuestionRequest;
import com.project.project.service.teacher.TextQuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/teacher/text-questions")
@RequiredArgsConstructor
public class TextQuestionController {

    private final TextQuestionService textQuestionService;

    @PostMapping
    public String addTextQuestion(
            @Valid @RequestBody CreateTextQuestionRequest request,
            Principal principal
    ) {
        textQuestionService.addTextQuestion(request, principal.getName());
        return "Text questions added successfully";
    }

    @GetMapping("/assignment/{assignmentId}")
    public List<TextQuestionResponse> getQuestions(
            @PathVariable Long assignmentId,
            Principal principal
    ) {
        return textQuestionService.getQuestionsByAssignment(
                assignmentId,
                principal.getName()
        );
    }

    @PutMapping("/{assignmentId}")
    public String updateTextQuestions(
            @PathVariable Long assignmentId,
            @RequestBody List<UpdateTextQuestionRequest> requests,
            Principal principal
    ) {
        textQuestionService.updateTextQuestions(
                assignmentId,
                requests,
                principal.getName()
        );
        return "Text questions updated successfully";
    }


}
