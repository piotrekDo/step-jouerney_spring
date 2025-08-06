package com.example.stepjourney.appUser;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AppUserRegisterDto {
    private String userEmail;
    private String password;
    private String firstName;
    private String lastName;
}
