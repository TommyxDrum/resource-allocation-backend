package it.tommasofloro.resource_allocation_backend.exception;

public class TimeReportAlreadyExist extends RuntimeException {
    public TimeReportAlreadyExist(Long functionId, Integer year, Integer month) {
        super("Il Time Report della funzione con id " + functionId + " dell'anno " + year + " e del mese " + month + " esiste già");
    }
}
