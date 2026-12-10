package it.tommasofloro.resource_allocation_backend.exception;

public class ActivityNotFoundException extends RuntimeException {

    public ActivityNotFoundException(Long activityId) {
        super("Attività non trovata con id: " + activityId);
    }
}
