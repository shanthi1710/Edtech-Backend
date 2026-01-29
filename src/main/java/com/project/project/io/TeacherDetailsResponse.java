package com.project.project.io;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class TeacherDetailsResponse {
    private Long id;
    private String name;
    private String email;
    private boolean enabled;
    private List<String> classNames;
}

