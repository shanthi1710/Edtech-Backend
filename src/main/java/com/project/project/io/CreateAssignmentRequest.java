package com.project.project.io;

import com.project.project.entity.AssignmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateAssignmentRequest {

    @NotBlank
    private String title;

    private String description;

    @NotNull
    private AssignmentType type;

    @NotNull
    //private Integer totalMarks;

    @NotNull
    private LocalDateTime dueDate;

    @NotNull
    private Long classId;
}
