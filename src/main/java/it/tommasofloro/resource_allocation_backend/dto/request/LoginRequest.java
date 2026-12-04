package it.tommasofloro.resource_allocation_backend.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String username,
         @NotBlank String password
) {
}
