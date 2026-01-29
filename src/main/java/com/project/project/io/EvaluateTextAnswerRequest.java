package com.project.project.io;

import lombok.Data;

@Data
public class EvaluateTextAnswerRequest {
    private Long textAnswerId;
    private Integer marksObtained;
}
