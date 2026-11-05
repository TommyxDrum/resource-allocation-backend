package it.tommasofloro.resource_allocation_backend.dto.response;

public record ErrorResponse(
        String code,
        String message
) {
}
