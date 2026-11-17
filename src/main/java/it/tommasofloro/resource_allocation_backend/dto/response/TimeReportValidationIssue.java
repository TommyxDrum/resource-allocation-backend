package it.tommasofloro.resource_allocation_backend.dto.response;

public record TimeReportValidationIssue(
        String code,
        String message,
        Long resourceId,
        Long allocationId
) {
}
