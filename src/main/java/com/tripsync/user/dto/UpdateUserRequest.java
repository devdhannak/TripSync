package com.tripsync.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(

        @NotBlank(message = "full name is required")
        @Size(max = 100)
        String fullName,

        @NotBlank(message = "email is required")
        @Size(max = 100)
        @Email(message = "Invalid email format")
        String email

) {
}
