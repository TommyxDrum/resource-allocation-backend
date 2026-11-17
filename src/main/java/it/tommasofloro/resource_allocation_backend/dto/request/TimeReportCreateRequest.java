package it.tommasofloro.resource_allocation_backend.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TimeReportCreateRequest(

        @NotNull(message = "La funzione è obbligatoria")
        @Positive(message = "L'id della funzione deve essere positivo")
        Long functionId,

        @NotNull(message = "L'anno del Time Report è obbligatorio")
        @Positive(message = "L'anno deve essere positivo")
        @Min(value = 2000,  message = "L'anno non può essere inferiore al 2000")
        Integer year,

        @NotNull(message = "Il mese del Time Report è obbligatorio")
        @Min(value = 1, message = "Il mese non può essere minore di 1")
        @Max(value = 12, message = "Il mese non può essere maggiore di 12")
        Integer month
) {
}
