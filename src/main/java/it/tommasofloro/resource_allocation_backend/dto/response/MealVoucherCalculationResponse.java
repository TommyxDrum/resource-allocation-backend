package it.tommasofloro.resource_allocation_backend.dto.response;

import java.util.Map;

public record MealVoucherCalculationResponse(
        Map<Long, Integer> vouchersByResourceId
) {
}
