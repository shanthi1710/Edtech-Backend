package com.project.project.io;

import lombok.Data;

@Data
public class LoginRequest {
    private String email;
    private String password;
}