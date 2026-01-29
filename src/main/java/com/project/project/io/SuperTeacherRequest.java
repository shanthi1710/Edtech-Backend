package com.project.project.io;

import com.project.project.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SuperTeacherRequest {
    @NotBlank
    private String name;

    @Email
    private String email;

    @NotNull
    private Role role;

    @Size(min = 6, max = 10)
    private String password;

    private Long classId;
}
