package it.tommasofloro.resource_allocation_backend.exception;

public class AllocationRuleException extends RuntimeException {

    private final String code;

    public AllocationRuleException(String message, String code) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
