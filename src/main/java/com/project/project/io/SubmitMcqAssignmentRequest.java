package com.project.project.io;

import lombok.Data;
import java.util.List;

@Data
public class SubmitMcqAssignmentRequest {

    private Long assignmentId;
    private List<McqAnswerItem> answers;

    @Data
    public static class McqAnswerItem {
        private Long questionId;
        private String selectedOption;
    }
}
