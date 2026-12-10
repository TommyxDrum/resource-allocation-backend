package it.tommasofloro.resource_allocation_backend.exception;

public class AllocationNotFoundException extends RuntimeException {

    public AllocationNotFoundException(Long allocationId, Long timeReportId) {
        super("Allocazione con id " + allocationId + "non trovata nel time report con id " + timeReportId);
    }
}
