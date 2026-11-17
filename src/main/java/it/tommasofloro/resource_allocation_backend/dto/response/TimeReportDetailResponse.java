package it.tommasofloro.resource_allocation_backend.dto.response;

import it.tommasofloro.resource_allocation_backend.entity.TimeReportStatus;

import java.util.List;

//DTO RESTITUITO UNA VOLTA CHE IL RESPONSABILE SELEZIONA UN TIME REPORT DI UN MESE E ANNO SPECIFICO - PASSO 2 CASO D'USO
//PER VISUALIZZARE IL DETTAGLIO DELLA RISORSA IL FRONTEND UTILIZZERA' LE INFORMAZIONI
public record TimeReportDetailResponse(
        Long id,
        Integer year,
        Integer month,
        Long functionId,
        String functionName,
        TimeReportStatus status,
        List<TimeReportResourceResponse> resources //Elenco delle risorse presenti nel time report
) {
}
