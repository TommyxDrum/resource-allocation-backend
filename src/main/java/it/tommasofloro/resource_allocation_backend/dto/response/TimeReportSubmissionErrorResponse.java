package it.tommasofloro.resource_allocation_backend.dto.response;

import java.util.List;

public record TimeReportSubmissionErrorResponse(
        String code,
        String message,
        List<TimeReportValidationIssue> issues
) {
}
