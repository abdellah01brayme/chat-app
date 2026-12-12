package com.awal.demo.userPart.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AuthRequestDTO(

        @NotBlank(message = "Email is required") @Email(message = "Email format is invalid") String email,

        @NotBlank(message = "Password is required") String password) {
}