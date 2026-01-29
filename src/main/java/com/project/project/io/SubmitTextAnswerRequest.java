package com.project.project.io;

import lombok.Data;

@Data
public class SubmitTextAnswerRequest {
    private Long questionId;
    private String answer;
}

