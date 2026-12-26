package com.tripsync.user.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "full name is required")
        @Size(max = 100)
        String fullName,

        @NotBlank(message = "email is required")
        @Size(max = 100)
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "password is required")
        @Size(min = 8,max = 50)
        String password
) {


}
