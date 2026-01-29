package com.project.project.io;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TextSubmissionResponse {

    private Long answerId;
    private String studentName;
    private String question;
    private String answer;
    private Integer marksObtained;
    private boolean evaluated;
}
