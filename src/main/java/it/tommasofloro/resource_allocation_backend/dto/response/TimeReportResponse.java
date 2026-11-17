package it.tommasofloro.resource_allocation_backend.dto.response;

import it.tommasofloro.resource_allocation_backend.entity.TimeReportStatus;

//DTO CHE MOSTRA LA LISTA DEI TIME REPORT - PASSAGGIO UNO DEL CASO D'USO
public record TimeReportResponse(
        Long id,
        Integer year,
        Integer month,
        Long function_id,
        TimeReportStatus status
) {
}
