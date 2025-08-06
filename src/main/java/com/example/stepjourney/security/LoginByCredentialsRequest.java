package com.example.stepjourney.security;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class LoginByCredentialsRequest {
    @Email
    private String userEmail;
    private String password;
}
