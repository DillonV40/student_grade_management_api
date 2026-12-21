package edu.university.grade_management.exception;

import edu.university.grade_management.model.response.AppResponseError;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Log4j2
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<AppResponseError> handleAppException(AppException ex) {

        return ResponseEntity
                .status(ex.getStatus())
                .body(AppResponseError.builder()
                        .statusCode(ex.getStatus().value())
                        .message(ex.getMessage())
                        .build());
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<AppResponseError> handleGenericFailures(RuntimeException ex) {

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(AppResponseError.builder()
                        .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                        .message("Fatal error, please reach out to an Admin")
                        .build());
    }
}
