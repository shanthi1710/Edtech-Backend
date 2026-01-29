package com.project.project.io;

import lombok.Data;
import java.util.List;

@Data
public class EvaluateTextAnswersBulkRequest {

    private List<TextEvaluationItem> evaluations;

    @Data
    public static class TextEvaluationItem {
        private Long textAnswerId;
        private Integer marksObtained;
    }
}

