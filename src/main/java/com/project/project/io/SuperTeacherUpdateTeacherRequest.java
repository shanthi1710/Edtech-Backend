package com.project.project.io;

import lombok.Data;

@Data
public class SuperTeacherUpdateTeacherRequest {
    private String name;
    private String email;
    private Long classId; // optional
}

