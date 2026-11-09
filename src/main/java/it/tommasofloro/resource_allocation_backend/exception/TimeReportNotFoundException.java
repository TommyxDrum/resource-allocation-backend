package it.tommasofloro.resource_allocation_backend.exception;

public class TimeReportNotFoundException extends RuntimeException {

    public TimeReportNotFoundException(Long functionId, Integer year, Integer month) {
        super("Time report non trovato per la funzione con id" + functionId + ", anno: " +  year + ", mese: " + month);
    }
}
