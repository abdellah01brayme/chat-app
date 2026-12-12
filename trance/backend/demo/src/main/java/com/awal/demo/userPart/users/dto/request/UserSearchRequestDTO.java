package com.awal.demo.userPart.users.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UserSearchRequestDTO(
    @NotBlank
    String searchTerm
) {    
}
