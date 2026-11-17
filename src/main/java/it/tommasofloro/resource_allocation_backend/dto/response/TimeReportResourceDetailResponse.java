package it.tommasofloro.resource_allocation_backend.dto.response;

import it.tommasofloro.resource_allocation_backend.entity.ResourceNote;

import java.math.BigDecimal;
import java.util.List;

public record TimeReportResourceDetailResponse(
        Long timeReportId,
        Long resourceId,
        String firstName,
        String lastName,
        String employeeCode,
        BigDecimal totalPercentage,
        List<AllocationResponse> allocations,
        ResourceNoteResponse note
) {
}
