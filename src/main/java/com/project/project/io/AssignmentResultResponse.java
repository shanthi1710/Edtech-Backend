package com.project.project.io;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AssignmentResultResponse {

    private Long assignmentId;
    private Integer totalMarks;
    private Integer obtainedMarks;
}
