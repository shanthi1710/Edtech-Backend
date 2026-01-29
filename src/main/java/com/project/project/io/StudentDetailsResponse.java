package com.project.project.io;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentDetailsResponse {

    private Long id;
    private String name;
    private String email;
    private boolean enabled;
    private String className;
}
