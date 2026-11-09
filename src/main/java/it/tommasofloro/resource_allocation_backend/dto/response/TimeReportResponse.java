package it.tommasofloro.resource_allocation_backend.dto.response;

import it.tommasofloro.resource_allocation_backend.entity.TimeReportStatus;

public record TimeReportResponse(
        Long id,
        Integer year,
        Integer month,
        Long function_id,
        TimeReportStatus status
) {
}
