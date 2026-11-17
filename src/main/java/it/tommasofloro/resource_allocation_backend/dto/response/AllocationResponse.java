package it.tommasofloro.resource_allocation_backend.dto.response;

import it.tommasofloro.resource_allocation_backend.entity.AllocationRole;

import java.math.BigDecimal;

public record AllocationResponse(
        Long id,
        Long timeReportId,
        Long resourceId,
        Long activityId,
        String activityCode,
        String activityName,
        BigDecimal percentage,
        AllocationRole role
) {
}
