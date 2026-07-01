package com.ordersaga.commerce.exception;

import com.ordersaga.contracts.ApiResponse;
import com.ordersaga.contracts.BusinessException;
import com.ordersaga.contracts.ErrorResponse;
import com.ordersaga.contracts.ResourceNotFoundException;
import com.ordersaga.contracts.UnauthorizedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ApiResponse<ErrorResponse>> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse<>(false, ex.getMessage(), new ErrorResponse("NOT_FOUND", ex.getMessage())));
    }

    @ExceptionHandler(BusinessException.class)
    ResponseEntity<ApiResponse<ErrorResponse>> handleBusiness(BusinessException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ApiResponse<>(false, ex.getMessage(), new ErrorResponse(ex.getCode(), ex.getMessage())));
    }

    @ExceptionHandler(UnauthorizedException.class)
    ResponseEntity<ApiResponse<ErrorResponse>> handleUnauthorized(UnauthorizedException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponse<>(false, ex.getMessage(), new ErrorResponse("UNAUTHORIZED", ex.getMessage())));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse<ErrorResponse>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .orElse("Validation failed");
        return ResponseEntity.badRequest()
                .body(new ApiResponse<>(false, message, new ErrorResponse("VALIDATION_ERROR", message)));
    }
}
