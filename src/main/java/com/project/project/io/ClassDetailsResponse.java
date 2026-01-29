package com.project.project.io;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ClassDetailsResponse {
    private Long id;
    private String name;
    private String description;
    private List<TeacherResponse> teachers;
    private List<StudentResponse> students;
}
