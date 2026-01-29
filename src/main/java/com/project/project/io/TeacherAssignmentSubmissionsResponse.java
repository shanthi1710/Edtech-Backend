package com.project.project.io;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TeacherAssignmentSubmissionsResponse {
    private Long studentId;
    private String studentName;
    private Integer totalMarksObtained;
    private Boolean submitted;
}

