package com.projectsByVivek.razorPayM.common.exception;

import com.projectsByVivek.razorPayM.common.ratelimit.RateLimitResult;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResources(DuplicateResourceException exception){
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of(exception.getErrorCode(),exception.getMessage()));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException exception){
        String errorCode = exception.getResourceName().toUpperCase()+"_NOT_FOUND";
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ErrorResponse.of(errorCode,exception.getMessage()));
    }
    @ExceptionHandler(BusinessRuleViolationException.class)
    public ResponseEntity<ErrorResponse> handleBusinessViolation(BusinessRuleViolationException exception){
        String errorCode = exception.getErrorCode();
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErrorResponse.of(errorCode,exception.getMessage()));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception,
                                                          HttpServletRequest request){
        List<ErrorResponse.FieldErrors> fieldErrors = exception.getBindingResult().getFieldErrors().stream()
                .map(fe-> new ErrorResponse.FieldErrors(fe.getField(),fe.getDefaultMessage()))
                .toList();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorResponse.of("VALIDATION_FAILED","Request Validation failed", fieldErrors));
    }
    @ExceptionHandler(RateLimitException.class)
    public ResponseEntity<ErrorResponse> handleRateLimit(RateLimitException exception){
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .header("X-RateLimit-Remaining" , "0")
                .header("Retry-After", String.valueOf(exception.getRemaining()))
                .header("X-RateLimit-Reset", String.valueOf(
                        Instant.now().plusSeconds(exception.getRetryAfterSeconds())))
                .body(ErrorResponse.of("RATE_LIMIT_EXCEEDED", exception.getMessage()));
    }
}
