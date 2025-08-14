package com.carlease.lease.exception;

import com.carlease.common.dto.ErrorResponse;
import com.carlease.lease.controller.LeaseControllerImpl;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice(assignableTypes = LeaseControllerImpl.class)
public class LeaseExceptionController {

    private static final Logger logger = LoggerFactory.getLogger(LeaseExceptionController.class);

    @ExceptionHandler(LeaseCalculationException.class)
    public ResponseEntity<ErrorResponse> handleLeaseCalculation(LeaseCalculationException ex, HttpServletRequest req) {
        logger.error("Lease calculation error", ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), req));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest req) {
        logger.error("Illegal argument in lease request", ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), req));
    }

    private ErrorResponse buildErrorResponse(HttpStatus status, String message, HttpServletRequest req) {
        return new ErrorResponse(
                String.valueOf(status.value()),
                message,
                Instant.now().toString(),
                req.getRequestURI()
        );
    }
}
