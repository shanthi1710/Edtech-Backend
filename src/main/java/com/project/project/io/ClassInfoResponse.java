package com.project.project.io;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ClassInfoResponse {
    private Long id;
    private String name;
    private String description;
    private boolean active;
}
