package com.project.project.io;

import com.project.project.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class SuperTeacherResponse {
    private Long id;
    private String name;
    private String email;
    private Role role;

    private List<String> classNames;

}
