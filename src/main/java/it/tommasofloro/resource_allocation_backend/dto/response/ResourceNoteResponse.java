package it.tommasofloro.resource_allocation_backend.dto.response;

public record ResourceNoteResponse(
        Long id,
        Long resourceId,
        Long timeReportId,
        String text
) {
}
