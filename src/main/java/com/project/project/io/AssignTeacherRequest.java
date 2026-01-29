package com.project.project.io;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignTeacherRequest {

    @NotNull
    private Long classId;

    @NotNull
    private Long teacherId;
}

