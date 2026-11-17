package it.tommasofloro.resource_allocation_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResourceNoteRequest(
        @NotBlank(message = "Il testo della nota è obbligatorip")
        @Size(
                max = 1000,
                message = "La nota non può superare 1000 caratteri"
        )
        String text
) {
}
