package com.project.project.io;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UpdateAssignmentRequest {

    private String title;
    private String description;
    private LocalDateTime dueDate;
}
