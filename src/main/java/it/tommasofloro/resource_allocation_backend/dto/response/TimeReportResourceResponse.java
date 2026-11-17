package it.tommasofloro.resource_allocation_backend.dto.response;

import java.math.BigDecimal;

//DTO CHE RAPPRESENTA LA RISORSA NEL CONTESTO DI
// UN DETERMINATO TIME REPORT (INFORMAZIONE CONTENUTA NELLA LISTA DEL DTO TIME-REPO)
//RAPPRESENTA UNA RISORSA LA RISORSA NELLA LISTA DEL TIME REPORT
public record TimeReportResourceResponse(
        Long resourceId,
        String firstName,
        String lastName,
        String employeeCode,
        BigDecimal totalPercentage //DIPENDE DAL TOTALE DELLE ALLOCAZIONI PER IL TIME REPORT SELEZIONATO
) {
}
