package com.project.project.io;

import com.project.project.entity.AssignmentType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class AssignmentResponse {

    private Long id;
    private String title;
    private AssignmentType type;
    //private Integer totalMarks;
    private LocalDateTime dueDate;
}
