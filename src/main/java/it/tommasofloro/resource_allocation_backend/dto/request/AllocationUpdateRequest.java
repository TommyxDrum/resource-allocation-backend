package it.tommasofloro.resource_allocation_backend.dto.request;

import it.tommasofloro.resource_allocation_backend.entity.AllocationRole;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record AllocationUpdateRequest(

        @NotNull
        @Positive(message = "L'id dell' allocazione deve essere positivo")
        Long id,

        @NotNull(message = "La risorsa è obbligatoria")
        @Positive(message = "L'id della risorsa deve essere positivo")
        Long resourceId,

        @NotNull(message = "L'attività è obbligatoria")
        @Positive(message = "L'id dell'attività deve essere positivo")
        Long activityId,

        @NotNull(message = "La percentuale è obbligatoria")
        @DecimalMin(value = "0", message = "La percentuale non può essere negativa")
        @DecimalMax(value = "100", message = "La percentuale non può superare 100")
        @Digits(
                integer = 3,
                fraction = 2,
                message = "La percentuale deve avere al massimo 3 cifre intere e 2 decimali")
        BigDecimal percentage,

        AllocationRole role

) {
}
