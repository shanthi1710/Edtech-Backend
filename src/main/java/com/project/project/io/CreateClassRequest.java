package com.project.project.io;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateClassRequest {

    @NotBlank
    private String name;

    private String description;
}
