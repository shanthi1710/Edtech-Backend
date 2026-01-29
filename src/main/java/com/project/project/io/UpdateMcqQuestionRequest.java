package com.project.project.io;

import lombok.Data;

@Data
public class UpdateMcqQuestionRequest {
    private String question;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correctOption;
    private Integer marks;
}


