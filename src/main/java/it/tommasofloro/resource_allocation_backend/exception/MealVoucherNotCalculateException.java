package it.tommasofloro.resource_allocation_backend.exception;

public class MealVoucherNotCalculateException extends RuntimeException{
    public MealVoucherNotCalculateException(Long timeReportId) {
        super("Il Time Report con id " + timeReportId + " deve essere in stato SUBMIT");
    }
}
