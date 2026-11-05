package it.tommasofloro.resource_allocation_backend.exception;

public class FunctionNotFoundException extends RuntimeException {

    public FunctionNotFoundException(Long functionalId) {
        super("Funzione non trovata con id: " + functionalId);
    }
}
