package com.project.project.io;

import lombok.Data;
import java.util.List;

@Data
public class SubmitTextAssignmentRequest {

    private Long assignmentId;
    private List<TextAnswerItem> answers;

    @Data
    public static class TextAnswerItem {
        private Long questionId;
        private String answer;
    }
}
