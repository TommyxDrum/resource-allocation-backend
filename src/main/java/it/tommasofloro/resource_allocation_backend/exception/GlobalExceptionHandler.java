package it.tommasofloro.resource_allocation_backend.exception;

import it.tommasofloro.resource_allocation_backend.dto.response.ErrorResponse;
import it.tommasofloro.resource_allocation_backend.dto.response.TimeReportSubmissionErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(FunctionNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleFunctionNotFound(
            FunctionNotFoundException exception) {

        log.debug("Consultazione risorsa {}", exception.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("FUNCTION_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(TimeReportNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTimeReportNotFound(
            TimeReportNotFoundException exception) {
        log.debug("Time Report non trovato: {}", exception.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("TIME_REPORT_NOT_FOUND", exception.getMessage()));
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleMethodValidation(
            HandlerMethodValidationException exception) {

        if (exception.isForReturnValue()) {
            log.error("Validazione della risposta fallita", exception);

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(
                            "INTERNAL_ERROR",
                            "Errore interno del server"
                    ));
        }

        String message = exception.getParameterValidationResults().stream()
                .flatMap(result -> result.getResolvableErrors().stream())
                .map(error -> error.getDefaultMessage())
                .filter(text -> text != null && !text.isBlank())
                .distinct()
                .collect(Collectors.joining("; "));

        if (message.isBlank()) {
            message = "Uno o più parametri della richiesta non sono validi";
        }

        log.debug("Validazione della richiesta fallita: {}", message);

        return ResponseEntity.badRequest()
                .body(new ErrorResponse("VALIDATION_ERROR", message));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception) {

        String message = "Formato non valido per il parametro '"
                + exception.getName() + "'";

        log.debug("Conversione del parametro fallita: {}",
                exception.getName());

        return ResponseEntity.badRequest()
                .body(new ErrorResponse(
                        "INVALID_PARAMETER",
                        message
                ));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException exception) {

        log.debug("Risorsa non trovata {} ", exception.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(
                        "RESOURCE_NOT_FOUND",
                        exception.getMessage()
                ));
    }

    @ExceptionHandler(ActivityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleActivityNotFound(
            ActivityNotFoundException exception) {

        log.debug("Attività non trovata {} ", exception.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(
                        "ACTIVITY_NOT_FOUND",
                        exception.getMessage()));
    }

    @ExceptionHandler(AllocationRuleException.class)
    public ResponseEntity<ErrorResponse> handleAllocationRule(
            AllocationRuleException exception) {

        log.debug("Regole di allocazione non rispettate [{}]: {} ",
                exception.getCode(),
                exception.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(
                        exception.getCode(),
                        exception.getMessage()
                ));
    }

    @ExceptionHandler(AllocationNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleAllocationNotFound(
            AllocationNotFoundException exception) {

        log.debug("Allocazione non trovata: {}", exception.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(
                        "ALLOCATION_NOT_FOUND",
                        exception.getMessage()
                ));
    }

    @ExceptionHandler(TimeReportAlreadyExist.class)
    public ResponseEntity<ErrorResponse> handleTimeReportAlreadyExist(TimeReportAlreadyExist exception) {

        log.debug("Time Report esistente: " + exception.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(
                        "TIME_REPORT_ALREADY_EXIST",
                        exception.getMessage()
                ));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException exception) {

        log.warn("Operazione rifiutata per violazione di un vincolo di integrità");
        log.debug("Dettaglio della violazione", exception);

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(
                        "DATA_INTEGRITY_CONFLICT",
                        "L'operazione è in conflitto con i vincoli dei dati"
                ));
    }

    @ExceptionHandler(TimeReportSubmissionException.class)
    public ResponseEntity<TimeReportSubmissionErrorResponse> handleSubmission(
            TimeReportSubmissionException exception) {

        log.debug("Invio Time Report rifiutato: {} errori "
                , exception.getIssues().size());

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new TimeReportSubmissionErrorResponse(
                        "TIME_REPORT_SUBMISSION_FAILED",
                        exception.getMessage(),
                        exception.getIssues()
                ));
    }

    @ExceptionHandler(MealVoucherNotCalculateException.class)
    public ResponseEntity<ErrorResponse> MealVoucherException(
            MealVoucherNotCalculateException exception) {

        log.debug("Time Report in stato DRAFT ", exception);

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(
                        "MEAL_VOUCHER_CALULATION_FAILED",
                        "Il Time Report deve essere in stato SUBMIT per essere elaborato"
                ));
    }
}