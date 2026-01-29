package com.project.project.io;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateMcqQuestionRequest {

    @NotNull
    private Long assignmentId;

    @NotNull
    private List<McqItem> questions;

    @Data
    public static class McqItem {

        private String question;
        private String optionA;
        private String optionB;
        private String optionC;
        private String optionD;
        private String correctOption; // A, B, C, D
        private Integer marks;
    }
}
