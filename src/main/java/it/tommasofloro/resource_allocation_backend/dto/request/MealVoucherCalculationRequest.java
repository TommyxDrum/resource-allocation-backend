package it.tommasofloro.resource_allocation_backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record MealVoucherCalculationRequest(
        @NotEmpty
        List<@NotNull @Valid ResourcePercentageRequest> resources
) {
}
