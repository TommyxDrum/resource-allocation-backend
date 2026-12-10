package it.tommasofloro.resource_allocation_backend.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ResourcePercentageRequest(
        @NotNull
        @Positive(message = "l'id deve essere positivo")
        Long resourceId,

        @NotNull
        @DecimalMin(value = "0", message = "Il valore non può essere negativo")
        @DecimalMax(value = "100", message = "Il valore non può superare 100%")
        BigDecimal totalPercentage
) {
}
