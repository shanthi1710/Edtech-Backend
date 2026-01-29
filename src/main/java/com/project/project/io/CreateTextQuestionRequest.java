package com.project.project.io;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateTextQuestionRequest {

    @NotNull
    private Long assignmentId;

    @NotNull
    private List<TextQuestionItem> questions;

    @Data
    public static class TextQuestionItem {
        private String question;
        private Integer marks;
    }
}
