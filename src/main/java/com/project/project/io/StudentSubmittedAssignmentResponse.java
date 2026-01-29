package com.project.project.io;

import com.project.project.entity.AssignmentType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class StudentSubmittedAssignmentResponse {

    private Long assignmentId;
    private String title;
    private AssignmentType type;
    private LocalDateTime dueDate;
    private String className;
    private boolean evaluated;
}
