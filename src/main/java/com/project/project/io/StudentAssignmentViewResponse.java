package com.project.project.io;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class StudentAssignmentViewResponse {

    private Long assignmentId;
    private String title;
    private String description;
    private String type;
    private LocalDateTime dueDate;

    private List<?> questions; // MCQ or TEXT
}
