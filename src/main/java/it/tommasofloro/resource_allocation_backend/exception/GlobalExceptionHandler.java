package it.tommasofloro.resource_allocation_backend.exception;

import it.tommasofloro.resource_allocation_backend.dto.response.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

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
}
