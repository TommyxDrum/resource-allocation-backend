package it.tommasofloro.resource_allocation_backend.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(Long resourceId) {
        super("Risorsa non trovata con id: " + resourceId);
    }
}
