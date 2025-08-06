package com.selflearning.store.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterNewUser {
    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 250, message = "Name must in between 3 to 255 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email is not valid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 8, message = "Password must in between 6 to 8 characters")
    private String password;
}
