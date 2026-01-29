package com.project.project.io;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TextQuestionResponse {
    private Long id;
    private String question;
    private Integer marks;
}
