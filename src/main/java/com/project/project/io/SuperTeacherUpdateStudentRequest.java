package com.project.project.io;

import lombok.Data;

@Data
public class SuperTeacherUpdateStudentRequest {
    private String name;
    private String email;
    private Long classId; // nullable
}
