package com.actions.inventory.exception;

import com.actions.inventory.dto.ErrorResponse;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class ApiExceptionHandler {

         @ExceptionHandler(MethodArgumentNotValidException.class)
         public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException exception, HttpServletRequest request) {
                Map<String, String> validationErrors = new LinkedHashMap<>();

              exception.getBindingResult()
                     .getFieldErrors()
                     .forEach(fieldError ->
                             validationErrors.put(
                                     fieldError.getField(),
                                     fieldError.getDefaultMessage()
                             )
                     );

             return buildErrorResponse(HttpStatus.BAD_REQUEST, "Validation failed", request, validationErrors);
         }

         @ExceptionHandler(ConstraintViolationException.class)
         public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException exception, HttpServletRequest request) {
               return buildErrorResponse(
                       HttpStatus.BAD_REQUEST,
                       exception.getMessage(),
                       request,
                       Map.of());
         }

         @ExceptionHandler(NoSuchElementException.class)
         public ResponseEntity<ErrorResponse> handleNotFound(NoSuchElementException exception,
                 HttpServletRequest request) {
              return buildErrorResponse(
                      HttpStatus.NOT_FOUND,
                      exception.getMessage(),
                      request,
                      Map.of());
         }

         @ExceptionHandler(IllegalArgumentException.class)
         public ResponseEntity<ErrorResponse> handleBadRequest(IllegalArgumentException exception, HttpServletRequest request) {
              return buildErrorResponse(
                      HttpStatus.BAD_REQUEST,
                      exception.getMessage(),
                      request,
                      Map.of());
         }

         @ExceptionHandler(MethodArgumentTypeMismatchException.class)
         public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException exception, HttpServletRequest request) {
             String message = "Invalid value for parameter: " + exception.getName();

             return buildErrorResponse(
                     HttpStatus.BAD_REQUEST,
                     message,
                     request,
                     Map.of());
         }

         @ExceptionHandler({HttpMessageNotReadableException.class, MissingRequestHeaderException.class})
         public ResponseEntity<ErrorResponse> handleInvalidRequest(Exception exception, HttpServletRequest request) {
               String message = "Invalid request body or required header is missing";

               if (exception.getCause() instanceof InvalidFormatException) {
                message = "One or more request values have an invalid format";
               }

               return buildErrorResponse(
                       HttpStatus.BAD_REQUEST,
                       message,
                       request,
                       Map.of()
               );
         }

         @ExceptionHandler(DataIntegrityViolationException.class)
         public ResponseEntity<ErrorResponse> handleDatabaseConstraintViolation(DataIntegrityViolationException exception, HttpServletRequest request) {
             return buildErrorResponse(
                     HttpStatus.CONFLICT,
                     "A record with the same unique value already exists",
                     request,
                     Map.of());
         }

         @ExceptionHandler(AccessDeniedException.class)
         public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException exception, HttpServletRequest request) {
               return buildErrorResponse(
                       HttpStatus.FORBIDDEN,
                       "You do not have permission to access this resource",
                       request,
                       Map.of());
         }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(Exception exception, HttpServletRequest request) {
        exception.printStackTrace();

        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                exception.getMessage(),
                request,
                Map.of());
    }

         private ResponseEntity<ErrorResponse> buildErrorResponse(HttpStatus status, String message, HttpServletRequest request, Map<String, String> validationErrors) {
               ErrorResponse errorResponse = new ErrorResponse(
                       Instant.now(),
                       status.value(),
                       status.getReasonPhrase(),
                       message,
                       request.getRequestURI(),
                       validationErrors
               );

               return ResponseEntity.status(status).body(errorResponse);
         }
}